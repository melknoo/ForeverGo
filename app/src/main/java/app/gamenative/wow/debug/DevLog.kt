package app.gamenative.wow.debug

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.os.Debug
import android.os.PowerManager
import android.os.SystemClock
import android.util.Log
import app.gamenative.wow.touch.BeaconState
import com.winlator.container.Container
import com.winlator.core.envvars.EnvVarRedaction
import com.winlator.core.envvars.EnvVars
import java.io.File
import kotlin.concurrent.thread
import timber.log.Timber

/**
 * Dev build only (`-Pdev`, [app.gamenative.BuildConfig.DEV]): logcat lines under `FGDEV-*` tags. Every call site checks the flag,
 * so the normal build never reaches this. Never pass login data, tokens, cookies or typed text here; log lengths instead.
 */
object DevLog {
    const val LAUNCH = "FGDEV-launch"
    const val WINE = "FGDEV-wine"
    const val STATS = "FGDEV-stats"
    const val SESSION = "FGDEV-session"

    private const val WINE_LINES_PER_S = 200
    private const val STATS_MS = 5_000L
    private val SECRET = Regex("token|pass|secret|key|auth", RegexOption.IGNORE_CASE)

    @JvmStatic
    fun launch(message: String) = Log.i(LAUNCH, message)

    fun session(message: String) = Log.i(SESSION, message)

    fun isSecret(name: String) = SECRET.containsMatchIn(name) || EnvVarRedaction.isRedacted(name)

    /** `NAME=value` per variable, one per line, with credential-like values masked. */
    @JvmStatic
    fun masked(env: EnvVars) = env.joinToString("\n") { "$it=${if (isSecret(it)) "<masked>" else env.get(it)}" }

    /** The container's settings, without its env (the launcher logs that, masked, once it is final). */
    fun container(c: Container) = with(c) {
        "container id=$id screen=$screenSize graphics=$graphicsDriver ($graphicsDriverConfig) dx=$dxWrapper ($dxWrapperConfig) wine=$wineVersion " +
            "audio=$audioDriver wow64=$isWoW64Mode fexcore=$fexCorePreset box64=$box64Version/$box64Preset cpus=$cpuList cpusWow64=$cpuListWoW64"
    }

    /** Every beacon bit by name, for a state-change line. */
    fun beacon(b: BeaconState?): String {
        if (b == null) return "gone"
        val flags = listOf(
            "session" to b.session, "window" to b.window, "uiHover" to b.uiHover, "typing" to b.typing, "edit" to b.edit,
            "padUi" to b.padUi, "combat" to b.combat, "lowHp" to b.lowHp, "noPad" to b.noPad, "cursorItem" to b.cursorItem,
            "alert" to b.alert, "interact" to b.interact, "hub" to b.hub, "dirty" to b.dirty, "press" to b.press, "error" to b.error,
            "reload" to b.reload,
        ).filter { (_, on) -> on }.joinToString("+") { (name) -> name }.ifEmpty { "none" }

        return "bits=0x${b.bits.toString(16)} $flags kind=${b.kind} dockRight=${"%.2f".format(b.dockRight)}"
    }

    /**
     * `NAME=value` lines from `extra_env.txt` in the debug folder, for trying driver switches (e.g. PANVK_DEBUG) per launch
     * without a rebuild: `adb push extra_env.txt /sdcard/Android/data/<package>/files/debug/`. Empty when there is no file.
     */
    fun extraEnv(context: Context): Map<String, String> = runCatching {
        File(DebugLog.dir(context), "extra_env.txt").readLines()
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.startsWith("#") && '=' in it }
            .associate { it.substringBefore('=').trim() to it.substringAfter('=').trim() }
    }.getOrDefault(emptyMap())

    /** The driver's own `driverVersion` from its installed meta.json; "?" when unreadable. */
    fun driverVersion(context: Context, driver: String) = runCatching {
        org.json.JSONObject(File(context.filesDir, "contents/adrenotools/$driver/meta.json").readText()).optString("driverVersion")
    }.getOrDefault("?")

    fun device(renderer: String) =
        "device=${Build.MANUFACTURER} ${Build.MODEL} soc=${if (Build.VERSION.SDK_INT >= 31) "${Build.SOC_MANUFACTURER} ${Build.SOC_MODEL}" else Build.HARDWARE} " +
            "android=${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT}) gpu=$renderer"

    private val wineLimit = RateLimit(WINE_LINES_PER_S)

    // Called on the process output threads; a log storm is cut to the limit so it can't stall the game.
    fun wine(line: String) {
        val dropped = wineLimit.take(SystemClock.uptimeMillis()) ?: return
        if (dropped > 0) Log.w(WINE, "($dropped lines dropped by the rate limit)")
        Log.i(WINE, line)
    }

    /** Lets through [perSecond] per 1 s window. [take] gives null to drop, else the count dropped since the last pass. */
    class RateLimit(private val perSecond: Int) {
        private var windowStart = 0L
        private var count = 0
        private var dropped = 0

        @Synchronized
        fun take(now: Long): Int? {
            if (now - windowStart >= 1_000L) {
                windowStart = now
                count = 0
            }
            if (count >= perSecond) {
                dropped++
                return null
            }
            count++
            return dropped.also { dropped = 0 }
        }
    }

    @Volatile
    private var statsRun = 0

    fun startStats(context: Context, fps: () -> Float) {
        val run = ++statsRun
        val app = context.applicationContext
        thread(isDaemon = true, name = "fgdev-stats") {
            var tick = 0
            while (run == statsRun) {
                runCatching { Log.i(STATS, stats(app, fps(), headroom = tick++ % 2 == 0)) }.onFailure { Log.w(STATS, "stats failed", it) }
                Thread.sleep(STATS_MS)
            }
        }
    }

    fun stopStats() = statsRun++

    // getThermalHeadroom returns NaN when called more often than every 10 s, so it's read every other 5 s tick.
    private fun stats(context: Context, fps: Float, headroom: Boolean): String {
        val power = context.getSystemService(PowerManager::class.java)
        val thermal = "thermal=${power.currentThermalStatus}" + if (headroom && Build.VERSION.SDK_INT >= 30) " headroom10s=${power.getThermalHeadroom(10)}" else ""
        val battery = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val batteryText = battery?.let {
            val level = it.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) * 100 / it.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
            "battery=${level}% ${it.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) / 10f}C"
        }.orEmpty()
        val gpu = listOfNotNull(read("/sys/class/kgsl/kgsl-3d0/gpuclk")?.toLongOrNull()?.let { "gpuclk=${it / 1_000_000}MHz" }, read("/sys/class/kgsl/kgsl-3d0/gpu_busy_percentage")?.let { "gpubusy=$it" })
        val cpus = File("/sys/devices/system/cpu/cpufreq").listFiles { f -> f.name.startsWith("policy") }.orEmpty().sortedBy { it.name }
            .mapNotNull { policy -> read("${policy.path}/scaling_cur_freq")?.toLongOrNull()?.let { "${policy.name}=${it / 1000}MHz" } }

        return (listOf("fps=${"%.1f".format(fps)}", thermal, batteryText) + gpu + cpus + "pss=${Debug.getPss() / 1024}MB").filter { it.isNotEmpty() }.joinToString(" ")
    }

    private fun read(path: String) = runCatching { File(path).readText().trim().takeIf { it.isNotEmpty() } }.getOrNull()

    /** Warnings and errors the app logs, with their stack traces. */
    class ErrorTree : Timber.Tree() {
        override fun isLoggable(tag: String?, priority: Int) = priority >= Log.WARN

        override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
            Log.println(priority, SESSION, "${tag?.let { "$it: " }.orEmpty()}$message${t?.let { "\n" + Log.getStackTraceString(it) }.orEmpty()}")
        }
    }
}
