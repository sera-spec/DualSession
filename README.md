# DualSession

DualSession is being rebuilt as an Android app-cloning manager for Samsung phones. The previous Roblox-only managed-profile launcher is preserved on the `legacy-profile-launcher` branch.

## Current engine

The first functional cloning engine is the open-source [TwinnDroid](https://github.com/starlightjulie/TwinnDroid) project, pinned as a Git submodule at commit `f37711a7b102d182c730d988cf63cedecc813f9e` (TwinnDroid 3.1.0, published 26 December 2026). Its source is licensed under GPL-3.0. Keep the submodule, upstream notices, and license when working on this project.

The app can create separately installed APK clones, rename them, and maintain separate app data and logins. It is not a full Android virtual machine. A clone is a modified and re-signed package, so apps that check their signature, integrity, or anti-tamper state may refuse to run. The number of usable copies is limited by the device's storage, memory, CPU, and Android's package/app restrictions.

The build script changes the launcher label from "TwinnDroid" to "DualSession". Other upstream attribution and license notices are retained. This is an initial engine integration, not a finished custom rebrand.

## Floating and minimized windows on Samsung

DualSession does not draw fake windows around apps. Clones are installed as separate Android apps. On supported Samsung One UI versions, open a clone, open **Recents**, tap its app icon, then choose **Open in pop-up view**. The window can be moved and resized. Its **Minimize** control turns it into a movable floating icon. Samsung documents this under [Multi window and App pairs](https://www.samsung.com/us/support/answer/ANS10002022/).

Whether two Roblox clients can stay active at the same time is a separate device/game test. A clone opening successfully does not prove Roblox login, integrity checks, background execution, or simultaneous gameplay will work.

## Build in GitHub Codespaces

1. Pull the latest repository changes.
2. Initialize the pinned engine submodule:
   ```bash
   git submodule update --init --recursive
   ```
3. Install the Android SDK packages if the Codespace has not already done so:
   ```bash
   bash .devcontainer/setup-android.sh
   export ANDROID_HOME="$HOME/android-sdk"
   export ANDROID_SDK_ROOT="$ANDROID_HOME"
   ```
   In the configured devcontainer, these variables point to `/home/vscode/android-sdk`.
4. Apply the DualSession launcher label:
   ```bash
   bash scripts/prepare-engine.sh
   ```
5. Build:
   ```bash
   cd DualSession
   ./gradlew assembleDebug
   ```

The debug APK should be at:

`DualSession/app/build/outputs/apk/debug/app-debug.apk`

GitHub Actions also builds the APK and uploads it as the `dualsession-debug-apk` artifact. The APK must still be installed and tested on the physical Galaxy S21 Ultra. A successful compile is not proof that Roblox cloning or multi-window gameplay works.

## First device test

1. Install the debug APK and open DualSession.
2. Grant its Android install permission when prompted.
3. Clone a simple, non-sensitive app first. Install the clone and confirm its app data is independent.
4. Open the original and clone separately.
5. Test Samsung pop-up view and minimize one copy to a floating icon.
6. Only then try Roblox. Do not assume it will clone or pass its own checks.

Do not use banking, payment, primary email, or other sensitive accounts inside experimental clones. Do not delete Secure Folder or reset the phone to make this prototype work.

## Source layout

- `DualSession/`: pinned upstream TwinnDroid Android project and cloning engine.
- `.devcontainer/`: browser-based Codespaces build environment.
- `.github/workflows/android-build.yml`: APK build and artifact upload.
- `scripts/prepare-engine.sh`: applies the local launcher-label change.
- `docs/DEVICE_TEST_PLAN.md`: physical-device acceptance checklist.
