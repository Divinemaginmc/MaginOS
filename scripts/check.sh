#!/usr/bin/env bash
# Local pre-flight for Magin OS. Mirrors the CI pipeline; run before pushing.
set -euo pipefail
cd "$(dirname "$0")/.."

echo "▸ Gradle wrapper"
./gradlew --version | sed -n '1,6p'

echo "▸ Unit tests"
./gradlew :app:testDebugUnitTest

echo "▸ Lint"
./gradlew :app:lintDebug

echo "▸ Debug APK"
./gradlew :app:assembleDebug

APK="$(find app/build/outputs/apk/debug -name '*.apk' | head -1)"
if [ -z "$APK" ]; then
  echo "✗ No debug APK produced" >&2
  exit 1
fi

echo "▸ APK identity: $APK"
AAPT2="$(find "${ANDROID_HOME:-$HOME/Android/Sdk}/build-tools" -name aapt2 2>/dev/null | sort -V | tail -1)"
if [ -n "${AAPT2:-}" ]; then
  "$AAPT2" dump badging "$APK" | grep -E "^package: name='io\.github\.divinemaginmc\.maginos'"
  "$AAPT2" dump xmltree "$APK" --file AndroidManifest.xml | grep -q 'android.intent.category.HOME'
  echo "✓ HOME contract verified"
else
  echo "! aapt2 not found; skipped APK manifest verification"
fi

echo "✓ All checks passed"
