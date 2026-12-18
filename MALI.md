# ForeverGo Beta 3 on Arm Mali

**Experimental.** A supported GPU name makes a device eligible for the driver check. Actual gameplay still needs verification on physical phones. No root or manual driver download is required.

## Eligible devices

Use a 64-bit ARM device running Android 12 (API 31) or later. ForeverGo matches the GPU reported by Android against the [PanVK r10 model list](https://github.com/JimVulkan/mali-panvk/releases/tag/v1.6.0). A phone brand or chipset family alone does not determine compatibility.

| GPU family | Models eligible for the bundled driver |
| --- | --- |
| Mali Bifrost | G31, G51, G52, G71, G72, G76 |
| Mali Valhall | G57, G68, G77, G78 |
| Later Mali and Immortalis | G610, G710, G615, G715, G720, G925, G1-Ultra |

On older Android versions or unlisted Mali models, the launcher warns before trying the system driver. These configurations are unsupported.

## Test a device

1. Open **ForeverGo Dev**. Check the detected GPU during setup. In **Settings → Graphics**, keep **Automatic** and 720p for the first run. Frame generation is off for Mali in this beta.
2. Press **Play**. Watch for a message that PanVK could not start. If it appears, this run uses the system driver. Record the phone model, GPU, Android version and any fallback.
3. Check character selection, enter the world, turn the camera and inspect terrain, character textures, text and icons. Check touch input and resume from the background. Exit the game normally, then launch it again.
4. If the game crashes or renders incorrectly, reopen the launcher and choose **This device’s own driver**. Press **Play** to compare. Mali devices stay in the launcher on startup so this setting remains accessible.
5. Share the furthest successful step and any visual errors in the [ForeverGo Discord](https://discord.gg/dxD5qAEGK). Omit account details, login codes, tokens and character names.

For a Dev build, inspect the **FGDEV-launch** PanVK probe result and the **FGDEV-wine** DXVK adapter name. A probe result beginning with `PanVK-` confirms that the separate process enumerated a Vulkan physical device with r10. Verify the adapter again in DXVK output to confirm what the game actually loaded. A passing probe cannot guarantee D3D11 compatibility, correct textures or stable gameplay.

A Dev build also applies `NAME=value` lines from `extra_env.txt` in its debug folder to the game's environment, so driver switches can be tried without a rebuild:

```sh
echo PANVK_DEBUG=sync > extra_env.txt
adb push extra_env.txt /sdcard/Android/data/app.wowforeverytouch.dev/files/debug/
```

Each applied line appears under **FGDEV-launch**. Delete the file to go back to the defaults.

## Test results

| Device | GPU | Android | Furthest step | Notes |
| --- | --- | --- | --- | --- |
| Galaxy S20 Ultra (SM-G988B, Exynos 990) | Mali-G77 MC11 | 13 | Intro cinematic (about 50 fps) | The GPU stops when the login screen starts: the screen turns black while sound continues. |

On the Galaxy S20 Ultra, PanVK r10 passes the probe and the game creates its D3D11 device on `Wrapper(PanVK-G77 MC11)`. The photosensitivity warning shows colored pixels or stripes. The intro runs smoothly. When the login screen's 3D scene starts, kbase terminates a GPU job and every following job fails:

```
E/MESA: kbase: atom 50 finished with event code 4, not DONE
E/MESA: kbase: atom 51 finished with event code 66, not DONE   (about 100 more)
E/MESA: panvk: the kbase submission did not complete
```

The game keeps running without presenting frames. `PANVK_DEBUG` set to `linear`, `sync`, `copy_gfx`, `no_extended_va_range` or `force_simultaneous`, and `RenderScale` 0.5, all fail at the same point. With **This device's own driver**, the game finds no suitable graphics card. This device has no working driver for the login screen with r10.

## Integration

The app uses the [upstream v1.6.0 binary](https://github.com/JimVulkan/mali-panvk/releases/tag/v1.6.0) from revision `58f2c55`. The component fetcher checks the original ZIP against `tools/components.sha256`. The app checks the extracted library digest before use. The original package can also be selected through the driver importer.

The private `:panvk` service uses the existing native AdrenoTools loader. A failed install, failure to bind, process death, ten-second timeout or unexpected renderer selects System for that launch. The game uses the existing D3D11 and DXVK path. The Android display renderer keeps its system Vulkan driver. There are no new native renderer binaries or changes to the Turnip packages.
