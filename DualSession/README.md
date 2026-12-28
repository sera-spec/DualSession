# DualSession 0.1 - Android Studio source project

A Roblox-focused Android profile launcher prototype for Samsung/Android phones.

## What it is designed to do

- Request creation of an Android managed (Work) Profile.
- Become the profile-owner app in that managed profile during Android's provisioning flow.
- Ask Android to install the existing `com.roblox.client` package in the managed profile.
- Launch the second-profile copy through Android's `CrossProfileApps` API.
- Provide a manual split-screen flow so the personal Roblox client can remain in one pane while the managed-profile client replaces DualSession in the other pane.

## Important limitations

- This is not an APK virtualizer. It does not copy or modify Roblox APK files, patch Roblox, bypass anti-cheat, or read account credentials.
- Android and Samsung decide whether a managed profile can be created. If the device has a conflicting profile/container configuration, the OS may reject provisioning. The app does not delete Secure Folder or remove existing profiles.
- Automatic installation of the second Roblox copy is best-effort. If Android does not allow `installExistingPackage`, install Roblox through Play Store inside the managed profile.
- Split-screen depends on Samsung's Multi window implementation and Roblox's own behavior. The app cannot force a non-resizable or background-pausing game to behave differently.
- The app requests cross-profile interaction permission. Android may require user approval or may not grant it on a particular software build.
- The source has not been built or tested on a physical S21 Ultra in this environment. Treat this as an initial prototype, not a verified working APK.

## Build

1. Install Android Studio with JDK 17 and Android SDK Platform 35.
2. Open this `DualSession` folder as an existing Android Studio project.
3. Allow Gradle sync to complete.
4. Build > Build Bundle(s) / APK(s) > Build APK(s).
5. Install the debug APK on the S21 Ultra.

## First-device test

1. Keep Secure Folder intact. Do not delete it for this test.
2. Open DualSession and tap **Create the second Android profile**.
3. Follow Android's managed-profile setup screens. If Samsung/Android refuses, stop and record the exact error; do not factory reset or remove containers just to force it.
4. Once complete, check that a second DualSession icon appears with a work-profile briefcase badge.
5. Open the work-profile DualSession icon once. If Roblox did not install automatically, install it from Play Store inside that profile.
6. Log into the second Roblox account in the work-profile copy.
7. Use the in-app split-screen instructions to arrange the clients.

## Roblox package ID

`com.roblox.client`

## Project structure

- `MainActivity.kt`: provisioning, permission request, status, and launching controls.
- `DualSessionAdminReceiver.kt`: managed-profile provisioning callback.
- `ProfileSideActivity.kt`: runs in the managed profile and launches its local Roblox copy.

During provisioning, the managed-profile admin allowlists the DualSession package for cross-profile use. Android still requires the user-facing cross-profile consent where applicable. This permission is used only to launch DualSession's own handoff activity in the managed profile; Roblox credentials and game data are not shared between profiles.
