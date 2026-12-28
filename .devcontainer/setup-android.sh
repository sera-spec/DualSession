#!/usr/bin/env bash
set -euo pipefail

SDK_ROOT="${ANDROID_SDK_ROOT:-$HOME/android-sdk}"
TOOLS_VERSION="15859902"
TOOLS_URL="https://dl.google.com/android/repository/commandlinetools-linux-${TOOLS_VERSION}_latest.zip"
WORK_DIR="$(mktemp -d)"
trap 'rm -rf "$WORK_DIR"' EXIT

mkdir -p "$SDK_ROOT/cmdline-tools/latest"
curl -fsSL "$TOOLS_URL" -o "$WORK_DIR/android-cli.zip"
unzip -q "$WORK_DIR/android-cli.zip" -d "$WORK_DIR/unpacked"
cp -a "$WORK_DIR/unpacked/cmdline-tools/." "$SDK_ROOT/cmdline-tools/latest/"

SDKMANAGER="$SDK_ROOT/cmdline-tools/latest/bin/sdkmanager"
yes | "$SDKMANAGER" --sdk_root="$SDK_ROOT" --licenses >/dev/null || true
"$SDKMANAGER" --sdk_root="$SDK_ROOT" \
  "platform-tools" \
  "platforms;android-36" \
  "build-tools;36.0.0"

echo
echo "Android SDK installed at: $SDK_ROOT"
echo "Build with: cd DualSession && ./gradlew assembleDebug"
