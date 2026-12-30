#!/usr/bin/env bash
# Build the original 1.11 APK payload. No production credentials are used.
set -euo pipefail
cd "$(dirname "$0")"
: "${ANDROID_HOME:?Set ANDROID_HOME to the Android SDK directory}"
export PATH="$ANDROID_HOME/build-tools/36.0.0:$PATH"
platform="$ANDROID_HOME/platforms/android-36/android.jar"
mkdir -p build
work=$(mktemp -d "$PWD/build/tmp.XXXXXX")
trap 'rm -r -- "$work"' EXIT
mkdir "$work/classes"
javac --release 11 -cp "$platform" -d "$work/classes" ./*.java
d8 --min-api 26 --lib "$platform" --output "$work" "$work"/classes/dk/w0bz/portrait/*.class
aapt package -f -M AndroidManifest.xml -S res -I "$platform" -F "$work/raw.apk"
(cd "$work"; aapt add raw.apk classes.dex)
zipalign -f 4 "$work/raw.apk" build/portrait-lab-unsigned.apk
echo "Built build/portrait-lab-unsigned.apk"
