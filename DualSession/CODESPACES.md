# Build DualSession in a browser with GitHub Codespaces

This project includes a Codespaces development-container configuration. It installs JDK 17, Gradle 8.9, and Android SDK Platform 35 / Build Tools 35.0.0 when the Codespace is created.

## 1. Put the project in GitHub

1. Sign in at https://github.com.
2. Create a new repository, for example `DualSession`.
3. Extract this ZIP on your computer.
4. Upload the **contents** of the `DualSession` folder to the repository. Upload the files and folders, not the ZIP file itself. Make sure `.devcontainer/devcontainer.json` and `.devcontainer/setup-android.sh` are included.
5. Commit the upload to the repository's `main` branch.

## 2. Open the browser IDE

1. Open the repository on GitHub.
2. Select **Code** > **Codespaces** > **Create codespace on main**.
3. Wait for the Codespace to finish its first-time setup. The setup installs the Android build tools.
4. Open the integrated terminal.

## 3. Build the APK

Run:

```bash
gradle assembleDebug
```

The debug APK should be created at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

In the Codespaces file explorer, open `app/build/outputs/apk/debug`, right-click `app-debug.apk`, and select **Download**. Transfer the APK to the S21 Ultra and install it.

## Notes

- This is a cloud build workflow. You do not need Android Studio installed locally.
- The first Codespace setup downloads the Android SDK and Gradle, so it requires a stable internet connection.
- This project is an experimental Roblox-focused Android profile manager, not a universal APK cloner. Building the APK does not prove managed-profile provisioning or simultaneous Roblox gameplay will work on a particular Samsung firmware. Test those separately on the phone.
- If the build fails, copy the complete terminal error and share it for troubleshooting.
