# Build DualSession in GitHub Codespaces

The repository layout keeps the Android Gradle project in the `DualSession/` subfolder. A repository-root `.devcontainer` now provisions Java 17, Gradle 8.9, and Android SDK Platform 35 automatically.

## 1. Open the browser IDE

1. Open https://github.com/sera-spec/DualSession.
2. Select **Code** > **Codespaces** > **Create codespace on main**.
3. Wait for the first-time container setup to finish. It downloads the Android command-line tools and required SDK packages.
4. Open the integrated terminal.

## 2. Build the APK

From the repository root, run:

```bash
cd DualSession
gradle assembleDebug
```

The debug APK is created at:

```
DualSession/app/build/outputs/apk/debug/app-debug.apk
```

In the Codespaces file explorer, open that path, right-click `app-debug.apk`, and select **Download**. Transfer the APK to the S21 Ultra and install it.

## 3. Alternative: GitHub Actions

Every push to `main` starts the **Android debug APK** workflow. Open the repository's **Actions** tab, select the successful run, and download the `dualsession-debug-apk` artifact.

## Notes

- This is a cloud build workflow. Android Studio is not required on your computer.
- Codespaces only builds the APK. It cannot test Android managed-profile provisioning or run Roblox clients.
- A successful build proves compilation only. It does not prove that your S21 Ultra accepts a managed profile or that Roblox stays active in split-screen.
- Keep Secure Folder intact during initial testing. If profile provisioning fails, record the exact message and stop. Do not factory reset the phone or remove containers to force this prototype to work.
