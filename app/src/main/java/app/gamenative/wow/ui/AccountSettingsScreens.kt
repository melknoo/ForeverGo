package app.gamenative.wow.ui

import java.io.File
import app.gamenative.wow.LayoutBackup
import java.util.Locale
import kotlin.math.roundToInt
import android.content.Context
import android.content.ClipData
import android.content.ClipboardManager
import kotlinx.coroutines.launch
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.Modifier
import androidx.annotation.StringRes
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.alpha
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Size
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.Composable
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.runtime.produceState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.OutlinedTextField
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight

import app.gamenative.R
import app.gamenative.BuildConfig
import app.gamenative.wow.input.ControllerPaddles
import app.gamenative.wow.input.KeyboardAppTyping
import app.gamenative.wow.ui.theme.Fw
import app.gamenative.wow.debug.DebugLog
import app.gamenative.wow.FrameGeneration
import app.gamenative.wow.GraphicsDrivers
import app.gamenative.wow.touch.TouchSide
import app.gamenative.wow.debug.DebugReport
import app.gamenative.wow.touch.TouchOption
import app.gamenative.wow.product.GameRegion
import app.gamenative.wow.product.RenderSize
import app.gamenative.ui.component.UiModeLabels
import app.gamenative.wow.touch.UiMode
import app.gamenative.wow.product.GameRegions
import app.gamenative.wow.product.RenderSizes
import app.gamenative.wow.touch.TouchSettings
import app.gamenative.wow.touch.TouchSpec
import app.gamenative.wow.ui.components.FwRow
import app.gamenative.wow.ui.components.Links
import app.gamenative.utils.renderReleaseNotes
import app.gamenative.wow.product.GameAccounts
import app.gamenative.wow.product.GameLanguage
import app.gamenative.wow.ui.components.FwChip
import app.gamenative.wow.product.GameLanguages
import app.gamenative.wow.ui.components.fwFocus
import app.gamenative.wow.touch.TouchLayoutStore
import app.gamenative.wow.ui.components.FwButton
import app.gamenative.wow.ui.components.FwDialog
import app.gamenative.wow.ui.components.FwLink
import app.gamenative.wow.ui.components.FwSlider
import app.gamenative.wow.ui.components.FwSwitch
import app.gamenative.wow.ui.components.FwTopBar
import app.gamenative.wow.ui.components.FwProgress
import app.gamenative.wow.ui.components.FwSegmented
import app.gamenative.wow.ui.components.FwButtonKind
import app.gamenative.wow.ui.components.FwSettingRow
import app.gamenative.ui.screen.wow.fitScreenSizeToWindow
import app.gamenative.ui.screen.wow.auth.BattleNetBrowserLogin


@Composable
internal fun FwPage(title: String, onBack: (() -> Unit)?, content: @Composable () -> Unit) {
    Column(Modifier.fillMaxSize().background(Fw.Ground)) {
        if (onBack != null) {
            FwTopBar(title, onBack)
        } else {
            Box(Modifier.fillMaxWidth().height(52.dp), contentAlignment = Alignment.CenterStart) {
                Text(
                    title,
                    style = Fw.Title.copy(fontSize = 18.sp),
                    modifier = Modifier.padding(start = 20.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(Fw.Rule))
        }
        Column(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
                .widthIn(max = 760.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) { content() }
    }
}

@Composable
internal fun FwSection(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title.uppercase(), style = Fw.Label)
        content()
    }
}

@Composable
fun AccountScreen(launcher: LauncherController, onBack: () -> Unit, onEditLogin: () -> Unit) {
    FwPage(stringResource(R.string.fw_account), onBack = null) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            if (maxWidth < 600.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    LoginCard(launcher, onEditLogin)
                    AccountCard(stringResource(R.string.fw_game_account)) { GameAccountSection(launcher) }
                    AccountCard(stringResource(R.string.fw_sign_in_method)) { BrowserLoginSection(launcher) }
                    AccountHelpCard()
                }
            } else {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        LoginCard(launcher, onEditLogin)
                        AccountCard(stringResource(R.string.fw_game_account)) { GameAccountSection(launcher) }
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        AccountCard(stringResource(R.string.fw_sign_in_method)) { BrowserLoginSection(launcher) }
                        AccountHelpCard()
                    }
                }
            }
        }
    }
}

@Composable
private fun AccountCard(title: String? = null, content: @Composable () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(Fw.Stone, Fw.CardShape)
            .border(1.dp, Fw.Rule, Fw.CardShape)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (title != null) Text(title, style = Fw.Heading)
        content()
    }
}

@Composable
private fun LoginCard(launcher: LauncherController, onEditLogin: () -> Unit) {
    AccountCard(stringResource(R.string.fw_battle_net_login)) {
        if (launcher.hasSavedLogin) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Filled.Check, contentDescription = null, tint = Fw.Ok, modifier = Modifier.size(18.dp))
                Text(stringResource(R.string.fw_saved), style = Fw.Text.copy(color = Fw.Ok))
            }
        }
        Text(
            if (launcher.hasSavedLogin) {
                stringResource(R.string.fw_your_email_and_password_are_saved_on)
            } else {
                stringResource(R.string.fw_no_login_saved_save_one_to_skip)
            },
            style = Fw.Text,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (launcher.hasSavedLogin) {
                FwButton(stringResource(R.string.fw_change_login), onEditLogin, kind = FwButtonKind.Ghost)
                FwButton(stringResource(R.string.fw_forget_login), launcher::forgetLogin, kind = FwButtonKind.Danger)
            } else {
                FwButton(stringResource(R.string.fw_save_login), onEditLogin)
            }
        }
    }
}

@Composable
private fun AccountHelpCard() {
    var blocked by rememberSaveable { mutableStateOf(false) }
    var how by rememberSaveable { mutableStateOf(false) }
    AccountCard {
        ExpandRow(stringResource(R.string.fw_can_t_log_in), blocked) { blocked = !blocked }
        if (blocked) BlockedLoginSection()
        ExpandRow(stringResource(R.string.fw_how_it_works), how) { how = !how }
        if (how) Text(stringResource(R.string.fw_when_you_press_play_the_app_hands), style = Fw.Secondary)
    }
}

@Composable
private fun ExpandRow(title: String, open: Boolean, onClick: () -> Unit) {
    FwSettingRow(title = title, onClick = onClick) {
        Icon(
            Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = Fw.Ash,
            modifier = Modifier.graphicsLayer { rotationZ = if (open) 90f else 0f },
        )
    }
}

/**
 * Account, Can't log in: Blizzard locks direct game logins from a network the account hasn't used (BLZ51914400,
 * after any CAPTCHA), and one sign-in on the web lifts it. BLZ51914500 is a password that didn't match.
 */
/**
 * How the game signs in: the saved email and password (the game's own login form), or Battle.net's sign-in page, which
 * gets the game a launcher session like the Battle.net app does. Battle.net rejects the password login on devices it
 * hasn't confirmed (BLZ51914400, upstream #57). The default; the first Play asks if the player hasn't picked one.
 */
@Composable
internal fun SignInMethodPicker(selected: Boolean, onPick: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
        SignInCard(
            stringResource(R.string.fw_sign_in_battlenet),
            stringResource(R.string.fw_sign_in_recommended),
            selected,
            Modifier.weight(1f),
        ) { onPick(true) }
        SignInCard(
            stringResource(R.string.fw_sign_in_game),
            stringResource(R.string.fw_sign_in_email),
            !selected,
            Modifier.weight(1f),
        ) { onPick(false) }
    }
}

@Composable
private fun SignInCard(title: String, detail: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    FwRow(selected = selected, onClick = onClick, modifier = modifier) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = Fw.Heading, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(detail, style = Fw.Secondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun BrowserLoginSection(launcher: LauncherController) {
    val context = LocalContext.current
    var browser by remember { mutableStateOf(BattleNetBrowserLogin.enabled(context)) }
    var which by remember { mutableStateOf(false) }
    if (!BattleNetBrowserLogin.available(context)) {
        Text(stringResource(R.string.fw_browser_login_unavailable), style = Fw.Secondary.copy(color = Fw.Warn))
        return
    }
    if (launcher.files.product != app.gamenative.wow.product.WowProduct.FOREVER) {
        Text(stringResource(R.string.fw_browser_login_forever_only), style = Fw.Secondary.copy(color = Fw.Warn))
    }
    SignInMethodPicker(browser) {
        BattleNetBrowserLogin.setEnabled(context, it)
        browser = it
    }
    FwLink(stringResource(R.string.fw_sign_in_which), onClick = { which = true })
    if (which) {
        FwDialog(
            title = stringResource(R.string.fw_sign_in_which),
            message = stringResource(R.string.fw_sign_in_which_browser),
            confirm = stringResource(R.string.fw_close),
            onConfirm = { which = false },
            onDismiss = { which = false },
            dismiss = null,
        ) {
            Text(stringResource(R.string.fw_sign_in_which_game), style = Fw.Secondary)
        }
    }
    // The page's cookies keep the last account signed in; signing out lets another account sign in next time.
    if (browser) {
        var signedOut by remember { mutableStateOf(false) }
        FwButton(stringResource(R.string.fw_browser_login_sign_out), {
            BattleNetBrowserLogin.signOut()
            signedOut = true
        }, kind = FwButtonKind.Ghost)
        if (signedOut) Text(stringResource(R.string.fw_browser_login_signed_out), style = Fw.Secondary)
    }
}

@Composable
private fun BlockedLoginSection() {
    val context = LocalContext.current
    var open by remember { mutableStateOf(false) }
    Text(stringResource(R.string.fw_login_blocked_hint), style = Fw.Secondary)
    FwButton(stringResource(R.string.fw_fix_a_blocked_login), { open = true }, kind = FwButtonKind.Ghost)
    if (open) {
        FwDialog(
            title = stringResource(R.string.fw_blocked_login),
            message = stringResource(R.string.fw_login_blocked_explanation),
            confirm = stringResource(R.string.fw_open_battle_net),
            onConfirm = {
                open = false
                Links.open(context, Links.BATTLE_NET)
            },
            onDismiss = { open = false },
            dismiss = stringResource(R.string.fw_close),
        ) {
            listOf(
                stringResource(R.string.fw_login_blocked_step_one),
                stringResource(R.string.fw_login_blocked_step_two),
                stringResource(R.string.fw_login_blocked_step_three),
                stringResource(R.string.fw_login_blocked_step_four),
            ).forEach { Text(it, style = Fw.Text) }
        }
    }
}

/** Account, Game account: which WoW account to play when the Battle.net login has several. */
@Composable
private fun GameAccountSection(launcher: LauncherController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val configWtf = launcher.files.product?.let { File(File(launcher.gamePath, it.flavorDir), "WTF/Config.wtf") }
    var current by remember { mutableStateOf(GameAccounts.chosen) }
    var typed by remember { mutableStateOf("") }
    val known by produceState(emptyList<String>(), configWtf) {
        value = withContext(Dispatchers.IO) { runCatching { GameAccounts.namesIn(configWtf!!.readLines()) }.getOrDefault(emptyList()) }
    }
    fun pick(name: String?) {
        GameAccounts.save(context, name)
        current = name
        if (name == null && configWtf != null) {
            // The app's last pick is still marked there, so the game would keep logging into it.
            scope.launch(Dispatchers.IO) {
                runCatching { if (configWtf.isFile) configWtf.writeText(GameAccounts.withoutAccountList(configWtf.readLines()).joinToString("\n") + "\n") }
            }
        }
    }
    Text(stringResource(R.string.fw_game_account_explanation), style = Fw.Secondary)
    Text(stringResource(R.string.fw_game_account_type_it), style = Fw.Secondary)
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FwChip(stringResource(R.string.fw_the_game_s_choice), current == null, { pick(null) })
        GameAccounts.suggestions(known, current).forEach { name ->
            FwChip(name, current.equals(name, ignoreCase = true), { pick(name) })
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        OutlinedTextField(
            typed,
            { typed = it },
            Modifier.weight(1f),
            singleLine = true,
            label = { Text(stringResource(R.string.fw_account_name)) },
            textStyle = Fw.Text,
        )
        val name = GameAccounts.clean(typed)
        FwButton(stringResource(R.string.fw_use), {
            pick(name)
            typed = ""
        }, enabled = name != null)
    }
}

private enum class SettingsPane(@StringRes val label: Int) {
    App(R.string.fw_app),
    Game(R.string.fw_settings_game),
    Controls(R.string.fw_controls),
    Graphics(R.string.fw_settings_graphics),
    Troubleshooting(R.string.fw_troubleshooting),
    About(R.string.fw_about),
}

@Composable
fun SettingsScreen(
    launcher: LauncherController,
    onBack: () -> Unit,
    onOpenControllerTest: () -> Unit = {},
    onShowTour: () -> Unit = {},
) {
    var touchPage by rememberSaveable { mutableStateOf(false) }
    BackHandler(enabled = touchPage) { touchPage = false }
    var selectedName by rememberSaveable { mutableStateOf(SettingsPane.App.name) }
    val panes = SettingsPane.entries
    val selected = panes.firstOrNull { it.name == selectedName } ?: panes.first()
    val paneWidth = if (LocalConfiguration.current.screenWidthDp < 720) 140.dp else 168.dp
    Column(Modifier.fillMaxSize().background(Fw.Ground)) {
        if (touchPage) {
            TouchControlsPage(onClose = { touchPage = false })
        } else {
            Row(Modifier.fillMaxSize()) {
                Column(Modifier.width(paneWidth).fillMaxHeight().padding(horizontal = 8.dp, vertical = 12.dp)) {
                    Row(Modifier.fillMaxWidth().padding(bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            stringResource(R.string.fw_settings),
                            style = Fw.Title.copy(fontSize = 18.sp),
                            modifier = Modifier.padding(start = 10.dp).weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                        panes.forEach { pane ->
                            SettingsCategoryButton(
                                label = stringResource(pane.label),
                                selected = pane == selected,
                                dot = pane == SettingsPane.App && launcher.appUpdate != null,
                                onClick = { selectedName = pane.name },
                            )
                        }
                    }
                }
                Box(Modifier.width(1.dp).fillMaxHeight().background(Fw.Rule))
                val scroll = rememberScrollState()
                LaunchedEffect(selected.name) { scroll.scrollTo(0) }
                Column(
                    Modifier.weight(1f).fillMaxHeight().verticalScroll(scroll).padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    when (selected) {
                        SettingsPane.App -> AppSection(launcher)
                        SettingsPane.Game -> {
                            RegionSection(launcher)
                            LanguageSection(launcher)
                        }
                        SettingsPane.Controls -> {
                            ControlsSection()
                            PhysicalKeyboardSection()
                            PaddlesSection()
                            FwSettingRow(
                                title = stringResource(R.string.fw_touch_controls),
                                subtitle = stringResource(R.string.fw_touch_controls_subtitle),
                                onClick = { touchPage = true },
                            ) {
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Fw.Ash)
                            }
                            FwSettingRow(title = stringResource(R.string.fw_tour_again), onClick = onShowTour)
                            FwSection(stringResource(R.string.fw_device)) {
                                Text(stringResource(R.string.fw_gpu_profile, launcher.gpu.edition), style = Fw.Data)
                            }
                        }
                        SettingsPane.Graphics -> {
                            ResolutionSection(launcher)
                            GraphicsDriverSection(launcher)
                            if (!launcher.gpu.isMali) FrameGenerationSection()
                            BatterySaverSection()
                        }
                        SettingsPane.Troubleshooting -> {
                            TroubleshootingSection(launcher, onOpenControllerTest)
                            LayoutBackupSection(launcher)
                        }
                        SettingsPane.About -> {
                            AboutSection()
                        }
                    }
                }
            }
        }
    }
}

private const val SOURCE_URL = "https://github.com/racha/ForeverGo"

// Credits shown in About; URLs mirror THIRD_PARTY_NOTICES.
private val AUTHOR_LINKS = listOf(
    "GitHub" to "https://github.com/racha",
    "CurseForge" to "https://www.curseforge.com/members/houselegend/projects",
)

private val UPSTREAM_PROJECTS = listOf(
    "WoW Foreverywhere" to "https://github.com/YoruDev-Ryland/WoWForeverywhere",
    "wow-forever-android" to "https://github.com/jaredgei/wow-forever-android",
    "GameNative" to "https://github.com/utkarshdalal/GameNative",
    "Winlator" to "https://github.com/brunodev85/winlator",
)

@Composable
private fun AboutSection() {
    val context = LocalContext.current
    val link: @Composable (String, String?, String) -> Unit = { title, subtitle, url ->
        FwSettingRow(title = title, subtitle = subtitle, onClick = { Links.open(context, url) }) {
            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, tint = Fw.Ash, modifier = Modifier.size(18.dp))
        }
    }

    FwSection(stringResource(R.string.fw_about)) {
        Text(stringResource(R.string.fw_about_made_by), style = Fw.Heading)

        AUTHOR_LINKS.forEach { (name, url) -> link(name, url.removePrefix("https://"), url) }

        link(stringResource(R.string.fw_source_code_on_github), SOURCE_URL.removePrefix("https://"), SOURCE_URL)
    }

    FwSection(stringResource(R.string.fw_about_built_on)) {
        Text(stringResource(R.string.fw_about_built_on_note), style = Fw.Secondary)

        UPSTREAM_PROJECTS.forEach { (name, url) -> link(name, url.removePrefix("https://"), url) }
    }

    Text(stringResource(R.string.fw_about_project), style = Fw.Secondary)
}

@Composable
private fun SettingsBackButton(onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    Box(
        Modifier
            .size(44.dp)
            .fwFocus(interaction, Fw.Shape, lift = false)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = stringResource(R.string.fw_back),
            tint = Color(0xFFE6DCCB),
        )
    }
}

@Composable
private fun SettingsCategoryButton(label: String, selected: Boolean, dot: Boolean, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    Box(
        Modifier
            .fillMaxWidth()
            .height(44.dp)
            .fwFocus(interaction, Fw.Shape, lift = false)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(34.dp)
                .background(if (selected) Color(0xFF213441) else Color.Transparent, Fw.Shape)
                .padding(start = 10.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                label,
                style = Fw.Heading.copy(fontSize = 13.sp, color = if (selected) Fw.Bone else Fw.Ash),
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (dot) Box(Modifier.size(7.dp).background(Fw.Accent, CircleShape))
        }
    }
}

@Composable
private fun AppSection(launcher: LauncherController) {
    FwSection(stringResource(R.string.fw_app)) {
        Text("ForeverGo v${BuildConfig.VERSION_NAME}", style = Fw.Text)
        val update = launcher.appUpdate
        if (update == null) {
            Text(
                if (launcher.appUpdateCheckFailed) stringResource(R.string.fw_couldn_t_reach_github_to_check_for) else stringResource(R.string.fw_no_app_update_found),
                style = Fw.Secondary,
            )
            FwButton(stringResource(R.string.fw_check_for_app_update), launcher::checkAppUpdate, kind = FwButtonKind.Ghost)
        } else {
            Text(stringResource(R.string.fw_version_1_s_is_available, update.version), style = Fw.Text.copy(color = Fw.Brass))
            if (update.notes.isNotBlank()) Text(renderReleaseNotes(update.notes), style = Fw.Secondary)
            if (launcher.isDownloadingAppUpdate) {
                Text(stringResource(R.string.fw_app_update_progress, (launcher.appUpdateProgress * 100).toInt()), style = Fw.Data)
                FwProgress(launcher.appUpdateProgress)
            } else {
                FwButton(if (launcher.downloadedApk?.exists() == true) stringResource(R.string.fw_install_update) else stringResource(R.string.fw_update_app), launcher::performAppUpdate)
            }
        }
    }
}

/** Settings, Troubleshooting: the controller test, debug logging and a report to attach to an issue. */
@Composable
private fun TroubleshootingSection(launcher: LauncherController, onOpenControllerTest: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var logging by remember { mutableStateOf(DebugLog.isEnabled(context)) }
    var building by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    var copied by remember { mutableStateOf(false) }
    FwSection(stringResource(R.string.fw_troubleshooting)) {
        Text(stringResource(R.string.fw_if_a_button_doesn_t_work_in), style = Fw.Secondary)
        FwButton(stringResource(R.string.fw_controller_test), onOpenControllerTest, kind = FwButtonKind.Ghost)
        Text(stringResource(R.string.fw_debug_report_explanation), style = Fw.Secondary)
        FwSegmented(
            options = listOf(stringResource(R.string.fw_debug_logging_off), stringResource(R.string.fw_debug_logging_on)),
            selected = if (logging) 1 else 0,
            onSelect = { index ->
                val value = index == 1
                DebugLog.setEnabled(context, value)
                logging = value
            },
            modifier = Modifier.fillMaxWidth(),
        )
        FwButton(if (building) stringResource(R.string.fw_preparing_report) else stringResource(R.string.fw_share_debug_report), {
            building = true
            failed = false
            scope.launch {
                val zip = withContext(Dispatchers.IO) {
                    runCatching { DebugReport.build(context, launcher.debugSummary(), launcher.gameFolder(), launcher.debugSecrets()) }.getOrNull()
                }
                building = false
                if (zip != null) DebugReport.share(context, zip) else failed = true
            }
        }, kind = FwButtonKind.Ghost, enabled = !building)
        if (failed) Text(stringResource(R.string.fw_couldn_t_put_the_report_together_try), style = Fw.Secondary.copy(color = Fw.Warn))

        FwButton(stringResource(R.string.fw_copy_diagnostics), {
            val clipboard = context.getSystemService(ClipboardManager::class.java)
            clipboard?.setPrimaryClip(ClipData.newPlainText("ForeverGo diagnostics", DebugReport.diagnostics(context)))
            copied = clipboard != null
        }, kind = FwButtonKind.Ghost)

        if (copied) Text(stringResource(R.string.fw_diagnostics_copied), style = Fw.Secondary)
    }
}

/** Settings, Troubleshooting: put back the Edit Mode layouts and keybinds the app saved before a launch. */
@Composable
private fun LayoutBackupSection(launcher: LauncherController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val gameFolder = launcher.gameFolder() ?: return
    var backups by remember { mutableStateOf(LayoutBackup.list(context, gameFolder)) }
    var picking by remember { mutableStateOf(false) }
    var confirming by remember { mutableStateOf<String?>(null) }
    var result by remember { mutableStateOf<LayoutBackup.Restore?>(null) }
    FwSection(stringResource(R.string.fw_layout_backups)) {
        Text(stringResource(R.string.fw_layout_backups_explanation, LayoutBackup.KEEP), style = Fw.Secondary)
        if (backups.isEmpty()) Text(stringResource(R.string.fw_layout_backups_none), style = Fw.Secondary)
        FwButton(stringResource(R.string.fw_restore_last_backup), { confirming = backups.first() }, kind = FwButtonKind.Ghost, enabled = backups.isNotEmpty())
        FwButton(stringResource(R.string.fw_restore_from), { picking = true }, kind = FwButtonKind.Ghost, enabled = backups.isNotEmpty())
        when (result) {
            LayoutBackup.Restore.DONE -> Text(stringResource(R.string.fw_restore_done), style = Fw.Secondary.copy(color = Fw.Brass))
            LayoutBackup.Restore.GAME_RUNNING -> Text(stringResource(R.string.fw_restore_game_running), style = Fw.Secondary.copy(color = Fw.Warn))
            LayoutBackup.Restore.MISSING -> Text(stringResource(R.string.fw_restore_failed), style = Fw.Secondary.copy(color = Fw.Warn))
            null -> Unit
        }
    }
    if (picking) {
        FwDialog(
            title = stringResource(R.string.fw_restore_from),
            message = stringResource(R.string.fw_restore_pick),
            confirm = stringResource(R.string.fw_close),
            onConfirm = { picking = false },
            onDismiss = { picking = false },
            dismiss = null,
        ) {
            Column(Modifier.heightIn(max = 240.dp).verticalScroll(rememberScrollState())) {
                backups.forEach { name ->
                    FwButton(LayoutBackup.label(name), {
                        picking = false
                        confirming = name
                    }, kind = FwButtonKind.Ghost, modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
    confirming?.let { name ->
        FwDialog(
            title = stringResource(R.string.fw_restore_backup_title, LayoutBackup.label(name)),
            message = stringResource(R.string.fw_restore_backup_message),
            confirm = stringResource(R.string.fw_restore),
            onConfirm = {
                confirming = null
                scope.launch {
                    result = withContext(Dispatchers.IO) { runCatching { LayoutBackup.restore(context, gameFolder, name) }.getOrDefault(LayoutBackup.Restore.MISSING) }
                    backups = LayoutBackup.list(context, gameFolder)
                }
            },
            onDismiss = { confirming = null },
            destructive = true,
        )
    }
}

/** Settings, Frame generation: the player's own Lossless.dll, which turns on the in-game LSFG tab. */
@Composable
private fun FrameGenerationSection() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var hasDll by remember { mutableStateOf(FrameGeneration.hasDll(context)) }
    var enabled by remember { mutableStateOf(FrameGeneration.isEnabled(context)) }
    var message by remember { mutableStateOf<String?>(null) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching { context.contentResolver.openInputStream(uri) }.getOrNull()
                    ?.let { FrameGeneration.import(context, it) } ?: FrameGeneration.ImportResult.FAILED
            }
            message = when (result) {
                FrameGeneration.ImportResult.OK -> null
                FrameGeneration.ImportResult.NOT_A_DLL -> context.getString(R.string.fw_lossless_invalid)
                FrameGeneration.ImportResult.NO_SHADERS -> context.getString(R.string.fw_lossless_no_shaders)
                FrameGeneration.ImportResult.FAILED -> context.getString(R.string.fw_lossless_read_failed)
            }
            hasDll = FrameGeneration.hasDll(context)
            enabled = FrameGeneration.isEnabled(context)
        }
    }
    FwSection(stringResource(R.string.fw_frame_generation)) {
        Text(stringResource(R.string.fw_frame_generation_explanation), style = Fw.Secondary)
        if (hasDll) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(true to stringResource(R.string.fw_on), false to stringResource(R.string.fw_off)).forEach { (value, label) ->
                    FwRow(selected = enabled == value, onClick = {
                        FrameGeneration.setEnabled(context, value)
                        enabled = value
                    }) {
                        Text(label, style = Fw.Text, modifier = Modifier.weight(1f))
                        if (enabled == value) Text(stringResource(R.string.fw_selected), style = Fw.Data.copy(color = Fw.Brass))
                    }
                }
            }
            val usable = remember(hasDll, message) { FrameGeneration.hasShaders(context) }
            if (usable) {
                Text(stringResource(R.string.fw_lossless_dll_added_a_change_applies_the), style = Fw.Data)
            } else {
                Text(stringResource(R.string.fw_frame_generation_missing_shaders), style = Fw.Secondary.copy(color = Fw.Warn))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FwButton(stringResource(R.string.fw_choose_another_file), { picker.launch(arrayOf("*/*")) }, kind = FwButtonKind.Ghost)
                FwButton(stringResource(R.string.fw_remove), {
                    FrameGeneration.remove(context)
                    hasDll = false
                    enabled = FrameGeneration.isEnabled(context)
                }, kind = FwButtonKind.Ghost)
            }
        } else {
            FwButton(stringResource(R.string.fw_choose_lossless_dll), { picker.launch(arrayOf("*/*")) }, kind = FwButtonKind.Ghost)
        }
        message?.let { Text(it, style = Fw.Secondary.copy(color = Fw.Warn)) }
    }
}

@Composable
private fun BatterySaverSection() {
    val context = LocalContext.current
    var on by remember { mutableStateOf(TouchSettings.batterySaver(context)) }
    var seconds by remember { mutableStateOf(TouchSettings.idleSeconds(context)) }
    fun change(next: Boolean) {
        on = next
        TouchSettings.setBatterySaver(context, next)
    }
    FwSection(stringResource(R.string.fw_battery)) {
        Text(stringResource(R.string.fw_battery_saver_hint), style = Fw.Secondary)
        FwSettingRow(title = stringResource(R.string.fw_battery_saver), onClick = { change(!on) }) {
            FwSwitch(on, { change(it) }, enabled = true)
        }
        FwSettingRow(title = stringResource(R.string.fw_battery_idle_after), modifier = if (on) Modifier else Modifier.alpha(0.4f)) {
            FwSlider(
                value = seconds.toFloat(),
                range = TouchSettings.IDLE_SECONDS_STEP.toFloat()..TouchSettings.IDLE_SECONDS_MAX.toFloat(),
                step = TouchSettings.IDLE_SECONDS_STEP.toFloat(),
                onChange = { raw ->
                    val next = (raw / TouchSettings.IDLE_SECONDS_STEP).roundToInt() * TouchSettings.IDLE_SECONDS_STEP
                    if (next == seconds) return@FwSlider
                    seconds = next
                    TouchSettings.setIdleSeconds(context, next)
                },
                valueLabel = stringResource(R.string.fw_battery_seconds, seconds),
                modifier = Modifier.width(200.dp),
            )
        }
    }
}

/** Settings, Physical keyboard: type Korean, Japanese or Chinese on a Bluetooth or USB keyboard (#101). */
@Composable
private fun PhysicalKeyboardSection() {
    val context = LocalContext.current
    var enabled by remember { mutableStateOf(KeyboardAppTyping.isEnabled(context)) }
    FwSection(stringResource(R.string.fw_physical_keyboard)) {
        Text(stringResource(R.string.fw_physical_keyboard_through_keyboard_app), style = Fw.Text)
        Text(stringResource(R.string.fw_physical_keyboard_through_keyboard_app_explanation), style = Fw.Secondary)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(true to stringResource(R.string.fw_on), false to stringResource(R.string.fw_off)).forEach { (value, label) ->
                FwRow(selected = enabled == value, onClick = {
                    KeyboardAppTyping.setEnabled(context, value)
                    enabled = value
                }) {
                    Text(label, style = Fw.Text, modifier = Modifier.weight(1f))
                    if (enabled == value) Text(stringResource(R.string.fw_selected), style = Fw.Data.copy(color = Fw.Brass))
                }
            }
        }
    }
}

/** Settings, Controls: back paddles on a handheld copy a pad button (#102). */
@Composable
private fun PaddlesSection() {
    val context = LocalContext.current
    var left by remember { mutableStateOf(ControllerPaddles.get(context, false)) }
    var right by remember { mutableStateOf(ControllerPaddles.get(context, true)) }
    val choices = ControllerPaddles.CHOICES
    // Same order as CHOICES.
    val labels = listOf(stringResource(R.string.fw_paddle_off), "A", "B", "X", "Y", "LB", "RB", "L3", "R3", "View", "Menu")
    fun cycle(rightPaddle: Boolean, current: Int): Int {
        val next = choices[(choices.indexOf(current) + 1) % choices.size]
        ControllerPaddles.set(context, rightPaddle, next)
        return next
    }
    FwSection(stringResource(R.string.fw_paddles)) {
        Text(stringResource(R.string.fw_paddles_explanation), style = Fw.Secondary)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            FwRow(selected = false, onClick = { left = cycle(false, left) }) {
                Text(stringResource(R.string.fw_paddle_left), style = Fw.Text, modifier = Modifier.weight(1f))
                Text(labels[choices.indexOf(left).coerceAtLeast(0)], style = Fw.Data)
            }
            FwRow(selected = false, onClick = { right = cycle(true, right) }) {
                Text(stringResource(R.string.fw_paddle_right), style = Fw.Text, modifier = Modifier.weight(1f))
                Text(labels[choices.indexOf(right).coerceAtLeast(0)], style = Fw.Data)
            }
        }
    }
}

/** Settings, Controls: the same UI mode as the in-game quick menu. */
@Composable
private fun ControlsSection() {
    val context = LocalContext.current
    var mode by remember { mutableStateOf(TouchSettings.uiMode(context)) }
    FwSection(stringResource(R.string.fw_controls)) {
        Text(stringResource(R.string.fw_controls_hint), style = Fw.Secondary)
        FwSegmented(
            options = UiMode.entries.map { stringResource(UiModeLabels.getValue(it)) },
            selected = UiMode.entries.indexOf(mode),
            onSelect = { index -> mode = UiMode.entries[index].also { TouchSettings.setUiMode(context, it) } },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

private class TouchRow(val option: TouchOption, @StringRes val label: Int, val parent: TouchOption? = null)

private val APP_TOUCH_ROWS = listOf(
    TouchRow(TouchOption.STICK, R.string.fw_touch_stick),
    TouchRow(TouchOption.STICK_AUTORUN, R.string.fw_touch_stick_autorun, TouchOption.STICK),
    TouchRow(TouchOption.STICK_LOCK, R.string.fw_touch_stick_lock, TouchOption.STICK),
    TouchRow(TouchOption.KEY_BUTTONS, R.string.fw_touch_key_buttons),
    TouchRow(TouchOption.MOD_LATCH, R.string.fw_touch_mod_latch),
    TouchRow(TouchOption.MIC, R.string.fw_touch_mic),
    TouchRow(TouchOption.TWO_FINGER_TURN, R.string.fw_touch_two_finger_turn),
    TouchRow(TouchOption.KB_SWIPE, R.string.fw_touch_kb_swipe),
    TouchRow(TouchOption.HAPTICS, R.string.fw_touch_haptics),
    TouchRow(TouchOption.PAD_HANDOFF, R.string.fw_touch_pad_handoff),
)

// Owned or shared by the in-game hub: listed read-only, with the value the app read back from the game.
private val ADDON_TOUCH_ROWS = listOf(
    TouchRow(TouchOption.WHEEL, R.string.fw_touch_wheel),
    TouchRow(TouchOption.WHEEL_FOLD, R.string.fw_touch_wheel_fold, TouchOption.WHEEL),
    TouchRow(TouchOption.WHEEL_ROW3_HIDE, R.string.fw_touch_wheel_row3_hide, TouchOption.WHEEL),
    TouchRow(TouchOption.WHEEL_EMPTY_FADE, R.string.fw_touch_wheel_empty_fade, TouchOption.WHEEL),
    TouchRow(TouchOption.QUICK_BUTTONS, R.string.fw_touch_quick_buttons),
    TouchRow(TouchOption.PET_CLUSTER, R.string.fw_touch_pet_cluster),
    TouchRow(TouchOption.CAST_ON_DOWN, R.string.fw_touch_cast_on_down),
    TouchRow(TouchOption.DOCK_LEFT, R.string.fw_touch_dock_left),
    TouchRow(TouchOption.ONE_WINDOW, R.string.fw_touch_one_window, TouchOption.DOCK_LEFT),
    TouchRow(TouchOption.WINDOW_SCALE, R.string.fw_touch_window_scale, TouchOption.DOCK_LEFT),
    TouchRow(TouchOption.DIM, R.string.fw_touch_dim, TouchOption.DOCK_LEFT),
    TouchRow(TouchOption.DIM_ALPHA, R.string.fw_touch_dim_alpha, TouchOption.DIM),
    TouchRow(TouchOption.BIG_CLOSE, R.string.fw_touch_big_close, TouchOption.DOCK_LEFT),
    TouchRow(TouchOption.WIN_CHARACTER, R.string.fw_touch_win_character, TouchOption.DOCK_LEFT),
    TouchRow(TouchOption.WIN_SPELLS, R.string.fw_touch_win_spells, TouchOption.DOCK_LEFT),
    TouchRow(TouchOption.WIN_MAP, R.string.fw_touch_win_map, TouchOption.DOCK_LEFT),
    TouchRow(TouchOption.WIN_SOCIAL, R.string.fw_touch_win_social, TouchOption.DOCK_LEFT),
    TouchRow(TouchOption.WIN_GROUP, R.string.fw_touch_win_group, TouchOption.DOCK_LEFT),
    TouchRow(TouchOption.WIN_COLLECTIONS, R.string.fw_touch_win_collections, TouchOption.DOCK_LEFT),
    TouchRow(TouchOption.WIN_NPC, R.string.fw_touch_win_npc, TouchOption.DOCK_LEFT),
    TouchRow(TouchOption.WIN_BANK, R.string.fw_touch_win_bank, TouchOption.DOCK_LEFT),
    TouchRow(TouchOption.WIN_MENUS, R.string.fw_touch_win_menus, TouchOption.DOCK_LEFT),
    TouchRow(TouchOption.WIN_OTHER, R.string.fw_touch_win_other, TouchOption.DOCK_LEFT),
    TouchRow(TouchOption.WIN_SIDE_FIT, R.string.fw_touch_win_side_fit, TouchOption.DOCK_LEFT),
    TouchRow(TouchOption.ITEM_MENU, R.string.fw_touch_item_menu),
    TouchRow(TouchOption.BAGS, R.string.fw_touch_bags),
    TouchRow(TouchOption.COMBINED_BAGS, R.string.fw_touch_combined_bags, TouchOption.BAGS),
    TouchRow(TouchOption.BAG_SCALE, R.string.fw_touch_bag_scale, TouchOption.BAGS),
    TouchRow(TouchOption.HUD, R.string.fw_touch_hud),
    TouchRow(TouchOption.HUD_TRACKER, R.string.fw_touch_hud_tracker, TouchOption.HUD),
    TouchRow(TouchOption.QUEST_BOX, R.string.fw_touch_quest_box, TouchOption.HUD_TRACKER),
    TouchRow(TouchOption.HUD_MINIMAP, R.string.fw_touch_hud_minimap, TouchOption.HUD),
    TouchRow(TouchOption.HUD_BUFFS, R.string.fw_touch_hud_buffs, TouchOption.HUD),
    TouchRow(TouchOption.HUD_CHAT, R.string.fw_touch_hud_chat, TouchOption.HUD),
    TouchRow(TouchOption.HUD_MICRO_MENU, R.string.fw_touch_hud_micro_menu, TouchOption.HUD),
    TouchRow(TouchOption.HUD_HIDE_BARS, R.string.fw_touch_hud_hide_bars),
    TouchRow(TouchOption.HUD_UNIT_FRAMES, R.string.fw_touch_hud_unit_frames),
    TouchRow(TouchOption.CHAT_PREVIEW, R.string.fw_touch_chat_preview),
    TouchRow(TouchOption.CHAT_PREVIEW_LINES, R.string.fw_touch_chat_preview_lines, TouchOption.CHAT_PREVIEW),
    TouchRow(TouchOption.TOUCH_STYLE, R.string.fw_touch_touch_style),
    TouchRow(TouchOption.PAD_STYLE, R.string.fw_touch_pad_style),
    TouchRow(TouchOption.FEEL_TARGETING, R.string.fw_touch_feel_targeting),
    TouchRow(TouchOption.FEEL_CAMERA, R.string.fw_touch_feel_camera),
    TouchRow(TouchOption.AUTO_LOOT, R.string.fw_touch_auto_loot),
    TouchRow(TouchOption.BIG_NAMEPLATES, R.string.fw_touch_big_nameplates),
    TouchRow(TouchOption.HIDE_TUTORIALS, R.string.fw_touch_hide_tutorials),
    TouchRow(TouchOption.BEACON, R.string.fw_touch_beacon),
)

private val TOUCH_PARENTS = (APP_TOUCH_ROWS + ADDON_TOUCH_ROWS).associate { it.option to it.parent }

@Composable
private fun TouchControlsPage(onClose: () -> Unit) {
    val context = LocalContext.current
    val values = remember { mutableStateMapOf<TouchOption, Any>().apply { TouchOption.entries.forEach { put(it, readTouch(context, it)) } } }
    fun on(option: TouchOption) = values[option] == true
    fun active(option: TouchOption): Boolean = (option.side == TouchSide.OVERLAY || on(TouchOption.ADDON_UI)) && (TOUCH_PARENTS[option]?.let { on(it) && active(it) } ?: true)
    fun change(option: TouchOption, value: Any) {
        TouchSettings.set(context, option, value)
        values[option] = value
    }
    fun valueOf(option: TouchOption) = values.getValue(option)
    val addonOn = on(TouchOption.ADDON_UI)
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().height(52.dp).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            SettingsBackButton(onClose)
            Text(
                stringResource(R.string.fw_touch_controls),
                style = Fw.Title.copy(fontSize = 18.sp),
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(stringResource(R.string.fw_settings_controls_path), style = Fw.Data, modifier = Modifier.padding(end = 12.dp))
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(Fw.Rule))
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(stringResource(R.string.fw_touch_controls_hint), style = Fw.Secondary)
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(Fw.Selected, Fw.CardShape)
                    .border(1.dp, Fw.SelectedLine, Fw.CardShape)
                    .padding(horizontal = 12.dp),
            ) {
                FwSettingRow(
                    title = stringResource(R.string.fw_touch_addon_ui),
                    onClick = { change(TouchOption.ADDON_UI, !addonOn) },
                ) {
                    FwSwitch(addonOn, { change(TouchOption.ADDON_UI, it) }, enabled = true)
                }
            }
            TouchGroupCard(R.string.fw_touch_group_overlay, APP_TOUCH_ROWS, { valueOf(it) }, { active(it) }, { option, value -> change(option, value) })
            AddonSettingsAccordion(ADDON_TOUCH_ROWS, { valueOf(it) }, { active(it) })
        }
    }
}

@Composable
private fun TouchGroupCard(
    title: Int,
    rows: List<TouchRow>,
    valueOf: (TouchOption) -> Any,
    active: (TouchOption) -> Boolean,
    onChange: (TouchOption, Any) -> Unit,
) {
    Column(TouchCard) {
        Text(stringResource(title).uppercase(), style = Fw.Label, modifier = Modifier.padding(vertical = 4.dp))
        rows.forEach { row ->
            val option = row.option
            TouchSettingLine(row, valueOf(option), active(option)) { onChange(option, it) }
            if (option == TouchOption.STICK) {
                TouchScaleRow(R.string.fw_touch_stick_size, listOf("stick"), active(option))
                StickDeadzoneRow(active(option))
            }
            if (option == TouchOption.KEY_BUTTONS) TouchScaleRow(R.string.fw_touch_key_size, TouchLayoutStore.KEY_IDS, active(option))
        }
    }
}

@Composable
private fun AddonSettingsAccordion(rows: List<TouchRow>, valueOf: (TouchOption) -> Any, active: (TouchOption) -> Boolean) {
    var open by rememberSaveable { mutableStateOf(false) }
    Column(TouchCard) {
        FwSettingRow(title = stringResource(R.string.fw_touch_addon_settings), subtitle = stringResource(R.string.fw_touch_change_in_game), onClick = { open = !open }) {
            Icon(if (open) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown, contentDescription = null, tint = Fw.Ash)
        }
        if (open) rows.forEach { row -> TouchSettingLine(row, valueOf(row.option), active(row.option)) {} }
    }
}

private val TouchCard = Modifier
    .fillMaxWidth()
    .background(Color(0xFF132029), Fw.CardShape)
    .border(1.dp, Color(0xFF1C2B36), Fw.CardShape)
    .padding(horizontal = 12.dp, vertical = 6.dp)

private fun readTouch(context: Context, option: TouchOption): Any = if (option.default is Boolean) TouchSettings.bool(context, option) else TouchSettings.float(context, option)

private fun touchDepth(option: TouchOption): Int {
    var depth = 0
    var parent = TOUCH_PARENTS[option]
    while (parent != null) {
        depth++
        parent = TOUCH_PARENTS[parent]
    }
    return depth
}

/** Depth 1 starts 10dp in. Depth 2+ starts at 12dp per level, so a grandchild is 24dp. */
@Composable
private fun TouchIndent(depth: Int, active: Boolean, content: @Composable () -> Unit) {
    val dim = if (active) Modifier else Modifier.alpha(0.4f)
    if (depth <= 0) {
        Box(dim.fillMaxWidth()) { content() }
        return
    }
    val lead = if (depth >= 2) (12 * depth).dp else 10.dp
    Box(
        dim
            .fillMaxWidth()
            .drawBehind {
                val x = lead.toPx()
                val w = 2.dp.toPx()
                drawRect(color = Fw.Rule, topLeft = Offset(x, 0f), size = Size(w, size.height))
            }
            .padding(start = lead + 2.dp + 12.dp),
    ) { content() }
}

@Composable
private fun TouchSettingLine(row: TouchRow, value: Any, active: Boolean, onChange: (Any) -> Unit) {
    TouchIndent(touchDepth(row.option), active) {
        // The in-game hub owns or shares these; the no-op click only lets a controller's focus walk the list.
        if (row.option.side == TouchSide.ADDON) {
            val shown = if (value is Boolean) stringResource(if (value) R.string.fw_on else R.string.fw_off) else touchSliderLabel(row.option, value as Float)
            FwSettingRow(title = stringResource(row.label), onClick = {}) { Text(shown, style = Fw.Data) }
        } else if (value is Boolean) {
            // Dimmed rows stay clickable. FwSettingRow.enabled would swallow the click.
            FwSettingRow(title = stringResource(row.label), onClick = { onChange(!value) }) {
                FwSwitch(value, { onChange(it) }, enabled = true)
            }
        } else {
            val option = row.option
            val number = value as Float
            FwSettingRow(title = stringResource(row.label)) {
                FwSlider(
                    value = number,
                    range = option.min..option.max,
                    step = option.step,
                    onChange = { raw ->
                        val next = snapStep(raw, option.min, option.max, option.step)
                        if (next != number) onChange(next)
                    },
                    valueLabel = touchSliderLabel(option, number),
                    modifier = Modifier.width(200.dp),
                )
            }
        }
    }
}

private fun snapStep(raw: Float, min: Float, max: Float, step: Float): Float {
    val clamped = raw.coerceIn(min, max)
    if (step <= 0f) return clamped
    return ((clamped / step).roundToInt() * step).coerceIn(min, max)
}

private fun touchSliderLabel(option: TouchOption, value: Float): String = when (option) {
    TouchOption.WINDOW_SCALE, TouchOption.BAG_SCALE -> "%.2f×".format(Locale.US, value)
    TouchOption.DIM_ALPHA -> "${(value * 100).roundToInt()}%"
    TouchOption.CHAT_PREVIEW_LINES -> "${value.roundToInt()}"
    else -> if (option.step >= 1f) "${value.roundToInt()}" else "%.2f".format(Locale.US, value)
}

/** Size of an Android-owned control, kept in the touch layout. Several ids share one row (both key buttons). */
@Composable
private fun TouchScaleRow(@StringRes label: Int, ids: List<String>, enabled: Boolean) {
    val context = LocalContext.current
    var scale by remember { mutableStateOf(TouchLayoutStore.scaleOf(context, ids.first())) }
    val range = TouchLayoutStore.scaleRange(ids.first())
    fun apply(raw: Float) {
        val next = ((raw.coerceIn(range.start, range.endInclusive) * 20).roundToInt() / 20f).coerceIn(range.start, range.endInclusive)
        if (next == scale) return
        scale = next
        ids.forEach { TouchLayoutStore.setScale(context, it, next) }
    }
    FwSettingRow(title = stringResource(label), modifier = if (enabled) Modifier else Modifier.alpha(0.4f)) {
        FwSlider(
            value = scale,
            range = range,
            step = 0.05f,
            onChange = { apply(it) },
            valueLabel = "%.2f×".format(Locale.US, scale),
            modifier = Modifier.width(200.dp),
        )
    }
}

/** Stick dead zone in whole percent; the overlay reads it when the game starts. */
@Composable
private fun StickDeadzoneRow(enabled: Boolean) {
    val context = LocalContext.current
    var percent by remember { mutableStateOf((TouchSettings.stickDeadzone(context) * 100).roundToInt()) }
    FwSettingRow(title = stringResource(R.string.fw_touch_stick_deadzone), modifier = if (enabled) Modifier else Modifier.alpha(0.4f)) {
        FwSlider(
            value = percent.toFloat(),
            range = 0f..TouchSpec.STICK_DEADZONE_MAX * 100,
            step = 1f,
            onChange = { raw ->
                val next = raw.roundToInt()
                if (next == percent) return@FwSlider
                percent = next
                TouchSettings.setStickDeadzone(context, next / 100f)
            },
            valueLabel = "$percent%",
            modifier = Modifier.width(200.dp),
        )
    }
}

/** Settings, Resolution: the game's screen size, from the device profile or picked here. */
@Composable
private fun ResolutionSection(launcher: LauncherController) {
    val context = LocalContext.current
    var current by remember { mutableStateOf(RenderSizes.selected) }
    FwSection(stringResource(R.string.fw_resolution)) {
        Text(stringResource(R.string.fw_the_size_the_game_runs_at_higher), style = Fw.Secondary)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            RenderSize.entries.forEach { r ->
                val result = remember(r) { fitScreenSizeToWindow(context, launcher.gpu.screenSize, r) }
                FwRow(selected = r == current, onClick = {
                    RenderSizes.save(context, r)
                    current = r
                }) {
                    Text(if (r == RenderSize.AUTO) stringResource(R.string.fw_automatic_for_this_device) else r.label, style = Fw.Text, modifier = Modifier.weight(1f))
                    Text(result, style = Fw.Data.copy(color = Fw.Ash))
                    if (r == current) Text(stringResource(R.string.fw_selected), style = Fw.Data.copy(color = Fw.Brass))
                }
            }
        }
    }
}

/** Settings, Graphics driver (#68): the device profile's driver, another built-in one, or an added adrenotools zip. */
@Composable
private fun GraphicsDriverSection(launcher: LauncherController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var drivers by remember { mutableStateOf(GraphicsDrivers.list(context, launcher.gpu)) }
    fun selected() = GraphicsDrivers.chosen(context)?.takeIf { name -> drivers.any { it.name == name } }
    var current by remember { mutableStateOf(selected()) }
    var message by remember { mutableStateOf<String?>(null) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val (result, name) = withContext(Dispatchers.IO) {
                runCatching { context.contentResolver.openInputStream(uri) }.getOrNull()
                    ?.let { GraphicsDrivers.import(context, it, launcher.gpu) } ?: (GraphicsDrivers.ImportResult.FAILED to null)
            }
            message = when (result) {
                GraphicsDrivers.ImportResult.OK -> null
                GraphicsDrivers.ImportResult.INCOMPATIBLE -> context.getString(R.string.fw_driver_incompatible)
                GraphicsDrivers.ImportResult.NOT_A_DRIVER -> context.getString(R.string.fw_graphics_driver_invalid)
                GraphicsDrivers.ImportResult.NAME_TAKEN -> context.getString(R.string.fw_graphics_driver_name_taken, name.orEmpty())
                GraphicsDrivers.ImportResult.TOO_LARGE -> context.getString(R.string.fw_graphics_driver_too_large)
                GraphicsDrivers.ImportResult.FAILED -> context.getString(R.string.fw_graphics_driver_read_failed)
            }
            drivers = GraphicsDrivers.list(context, launcher.gpu)
            if (result == GraphicsDrivers.ImportResult.OK && name != null) {
                GraphicsDrivers.choose(context, name)
                current = name
            }
        }
    }
    FwSection(stringResource(R.string.fw_graphics_driver)) {
        val explanation = when {
            !launcher.gpu.isMali -> stringResource(R.string.fw_graphics_driver_explanation)
            launcher.gpu.supported -> stringResource(R.string.fw_mali_driver)
            else -> stringResource(R.string.fw_mali_unsupported, launcher.gpu.label)
        }
        Text(explanation, style = Fw.Secondary)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            FwRow(selected = current == null, onClick = {
                GraphicsDrivers.choose(context, null)
                current = null
            }) {
                Text(stringResource(R.string.fw_automatic_for_this_device), style = Fw.Text, modifier = Modifier.weight(1f))
                Text(launcher.gpu.driver, style = Fw.Data.copy(color = Fw.Ash))
                if (current == null) Text(stringResource(R.string.fw_selected), style = Fw.Data.copy(color = Fw.Brass))
            }
            drivers.forEach { d ->
                FwRow(selected = d.name == current, onClick = {
                    GraphicsDrivers.choose(context, d.name)
                    current = d.name
                }) {
                    Text(
                        if (d.name == GraphicsDrivers.SYSTEM) stringResource(R.string.fw_graphics_driver_system) else d.name,
                        style = Fw.Text,
                        modifier = Modifier.weight(1f),
                    )
                    if (d.version.isNotEmpty()) Text(d.version, style = Fw.Data.copy(color = Fw.Ash))
                    if (d.name == current) Text(stringResource(R.string.fw_selected), style = Fw.Data.copy(color = Fw.Brass))
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FwButton(stringResource(R.string.fw_graphics_driver_add), { picker.launch(arrayOf("application/zip", "application/x-zip-compressed", "application/octet-stream")) }, kind = FwButtonKind.Ghost)
            drivers.firstOrNull { it.added && it.name == current }?.let { picked ->
                FwButton(stringResource(R.string.fw_remove), {
                    scope.launch {
                        withContext(Dispatchers.IO) { GraphicsDrivers.remove(context, picked.name) }
                        drivers = GraphicsDrivers.list(context, launcher.gpu)
                        current = selected()
                    }
                }, kind = FwButtonKind.Ghost)
            }
        }
        message?.let { Text(it, style = Fw.Secondary.copy(color = Fw.Warn)) }
    }
}

/** Settings, Region: the Battle.net region the game plays in, written as its portal at the next launch. */
@Composable
private fun RegionSection(launcher: LauncherController) {
    val context = LocalContext.current
    val branch = remember(launcher.gamePath, launcher.files.product) {
        app.gamenative.wow.product.BuildInfo.read(File(launcher.gamePath))?.active(launcher.files.product)?.get("Branch")
    }
    // Where the game will log in: until a region is picked, that's the portal already in its Config.wtf (#46).
    var current by remember(branch) { mutableStateOf(GameRegions.shown(branch, launcher.gamePortal())) }
    FwSection(stringResource(R.string.fw_region)) {
        Text(stringResource(R.string.fw_the_battle_net_region_you_play_in), style = Fw.Secondary)
        // An update in progress downloads the region it started with, so the region can't change under it.
        if (launcher.isUpdating) Text(stringResource(R.string.fw_you_can_change_the_region_once_the), style = Fw.Secondary.copy(color = Fw.Warn))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            GameRegion.entries.forEach { r ->
                FwRow(selected = r == current, onClick = {
                    // Picking the region already shown still saves it when none was picked, so the game is set to it.
                    if (launcher.isUpdating || (r == current && GameRegions.chosen != null)) return@FwRow
                    GameRegions.save(context, r)
                    current = r
                    // Regions can be on different builds, so the install may now need an update.
                    launcher.checkVersionStatus()
                }) {
                    Text(regionLabel(r), style = Fw.Text, modifier = Modifier.weight(1f))
                    Text(r.portal, style = Fw.Data.copy(color = Fw.Ash))
                    if (r == current) Text(stringResource(R.string.fw_selected), style = Fw.Data.copy(color = Fw.Brass))
                }
            }
        }
    }
}

/**
 * Settings, Game language: the language of the game's text and voices (#63). A pick the install doesn't have yet
 * offers a download, a repair in that language; the game starts in it once that's done.
 */
@Composable
private fun LanguageSection(launcher: LauncherController) {
    val context = LocalContext.current
    val installed = remember(launcher.gamePath, launcher.files.product, launcher.isUpdating) { launcher.installedLanguage() }
    var current by remember(installed) { mutableStateOf(GameLanguages.chosen ?: GameLanguage.fromCode(installed)) }
    val needsDownload = current != null && !current!!.code.equals(installed, ignoreCase = true)
    FwSection(stringResource(R.string.fw_game_language)) {
        Text(stringResource(R.string.fw_game_language_explanation), style = Fw.Secondary)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            GameLanguage.entries.forEach { l ->
                FwRow(selected = l == current, onClick = {
                    if (launcher.isUpdating) return@FwRow
                    GameLanguages.save(context, l)
                    current = l
                }) {
                    Text(l.label, style = Fw.Text, modifier = Modifier.weight(1f))
                    Text(l.code, style = Fw.Data.copy(color = Fw.Ash))
                    if (l == current) Text(stringResource(R.string.fw_selected), style = Fw.Data.copy(color = Fw.Brass))
                }
            }
        }
        if (launcher.isUpdating) {
            Text(launcher.updateStatusText, style = Fw.Secondary)
        } else if (needsDownload) {
            FwButton(stringResource(R.string.fw_download_language, current!!.label), { launcher.downloadLanguage() }, enabled = !launcher.busy)
        }
        launcher.errorMessage?.let { Text(it, style = Fw.Secondary.copy(color = Fw.Warn)) }
    }
}

@Composable
internal fun regionLabel(region: GameRegion): String = stringResource(when (region) {
    GameRegion.US -> R.string.fw_region_us
    GameRegion.EU -> R.string.fw_region_eu
    GameRegion.KR -> R.string.fw_region_kr
    GameRegion.TW -> R.string.fw_region_tw
})
