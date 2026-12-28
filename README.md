# DualSession

DualSession is an experimental Android profile launcher prototype focused on running a second Roblox installation in a separate Android managed profile.

## Project

The Android Gradle project is in [DualSession/](DualSession/).

## Build in GitHub Codespaces

1. Open this repository on GitHub.
2. Select **Code → Codespaces → Create codespace on main**.
3. Wait for the first-time container setup to finish. The root `.devcontainer` configuration installs Java 17, Gradle 8.9, and Android SDK Platform 35.
4. In the terminal, run:

```bash
cd DualSession
gradle assembleDebug
```

The APK is generated at:

```
DualSession/app/build/outputs/apk/debug/app-debug.apk
```

## Build through GitHub Actions

A push to `main` also starts the **Android debug APK** workflow. Open the repository's **Actions** tab, select the successful run, and download the `dualsession-debug-apk` artifact.

## Important limitations

This is not a virtual Android device or a universal APK cloner. It uses Android's managed-profile APIs. Android/Samsung may block profile provisioning, especially when another managed container is already present. The app cannot force Roblox to remain active in split-screen or override Roblox's resizing/background behavior.

The app has not yet been verified on a physical Samsung Galaxy S21 Ultra. A successful APK build only verifies compilation, not device compatibility or simultaneous Roblox gameplay.
