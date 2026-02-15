#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "${SCRIPT_DIR}/.." && pwd)"
cd "$REPO_ROOT"

SDK_ROOT="${ANDROID_SDK_ROOT:-${ANDROID_HOME:-$HOME/Android/Sdk}}"
ADB="$SDK_ROOT/platform-tools/adb"
EMU="$SDK_ROOT/emulator/emulator"
AVD_NAME="${1:-${ANDROID_AVD_NAME:-}}"

if [[ ! -x "$ADB" ]]; then
  echo "adb not found at $ADB"
  echo "Set ANDROID_SDK_ROOT or ANDROID_HOME to your SDK path."
  exit 1
fi

connected_device="$($ADB devices | awk 'NR>1 && $2=="device" {print $1; exit}')"
if [[ -z "$connected_device" ]]; then
  if [[ ! -x "$EMU" ]]; then
    echo "No connected device and emulator binary not found at $EMU"
    exit 1
  fi

  if [[ -z "$AVD_NAME" ]]; then
    AVD_NAME="$($EMU -list-avds | head -n 1)"
  fi

  if [[ -z "$AVD_NAME" ]]; then
    echo "No connected device and no AVD configured."
    echo "Create an emulator in Android Studio Device Manager first."
    exit 1
  fi

  echo "Starting emulator: $AVD_NAME"
  nohup "$EMU" -avd "$AVD_NAME" >/tmp/gitjot-emulator.log 2>&1 &

  echo "Waiting for emulator boot..."
  $ADB wait-for-device
  until [[ "$($ADB shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" == "1" ]]; do
    sleep 2
  done
else
  echo "Using connected device: $connected_device"
fi

./gradlew assembleDebug installDebug
