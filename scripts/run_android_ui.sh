#!/usr/bin/env bash
set -euo pipefail
evmap_root="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.." && pwd)"
mkdir -p "$evmap_root/tmp/ui-artifacts"
# Capture while emulator-runner still owns a live device, including a failed Gradle run.
trap 'adb logcat -d > "$evmap_root/tmp/ui-artifacts/logcat.txt" 2>&1 || true' EXIT
cd "$evmap_root/mobileApp"
bash ./gradlew --no-daemon :app:connectedDebugAndroidTest \
  -Pandroid.testInstrumentationRunnerArguments.notClass=com.evmap.mobileapp.e2e.EventLifecycleE2eTest,com.evmap.mobileapp.e2e.UpgradeStateTest
