#!/usr/bin/env bash
# Copyright (c) 2026 shyakdas
# Runs the Compose UI tests and the Maestro flows on the running emulator.
# When a Maestro flow fails, prints the crash log and what a fresh launch shows,
# so the job log alone says why.
set -uo pipefail

APP_ID=com.moneytrack.dev

# A slow CI emulator sometimes shows "Pixel Launcher isn't responding" over the app, which blocks
# every flow after it. Ask Android not to show those dialogs during the run.
adb shell settings put global hide_error_dialogs 1 || true

./gradlew :app:connectedDevDebugAndroidTest || exit 1
adb install -r app/build/outputs/apk/dev/debug/app-dev-debug.apk || exit 1

status=0
maestro test --exclude-tags hindi --format junit --output build/maestro-report.xml .maestro || status=1

if [ "$status" -ne 0 ]; then
  echo "::group::Crash log"
  adb logcat -d -b crash || true
  echo "::endgroup::"
  echo "::group::Screen 20 seconds after a fresh launch"
  adb shell pm clear "$APP_ID" || true
  adb shell monkey -p "$APP_ID" -c android.intent.category.LAUNCHER 1 || true
  sleep 20
  adb shell uiautomator dump /sdcard/window.xml || true
  adb shell cat /sdcard/window.xml | grep -o 'text="[^"]*"\|content-desc="[^"]*"' | grep -v '=""' || true
  echo "::endgroup::"
  # The check above cleared the app's data. The Hindi flow expects Home, so walk through
  # first-run again; otherwise one failed flow above also fails the Hindi flow.
  maestro test .maestro/subflows/start_fresh.yaml || true
fi

adb shell cmd locale set-app-locales "$APP_ID" --locales hi
maestro test --include-tags hindi --format junit --output build/maestro-hindi-report.xml .maestro || status=1

exit "$status"
