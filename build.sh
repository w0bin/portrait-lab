#!/usr/bin/env bash
# Build the current APK payload. No production credentials are used.
set -euo pipefail
cd "$(dirname "$0")"
: "${ANDROID_HOME:?Set ANDROID_HOME to the Android SDK directory}"
export PATH="$ANDROID_HOME/build-tools/36.0.0:$PATH"
platform="$ANDROID_HOME/platforms/android-36/android.jar"
mkdir -p build
work=$(mktemp -d "$PWD/build/tmp.XXXXXX")
trap 'rm -r -- "$work"' EXIT
mkdir "$work/classes"
parser="$PWD/build/parser.jar"
if [[ ! -f "$parser" ]]; then
    curl -fsSL https://repo.maven.apache.org/maven2/org/jsoup/jsoup/1.24.1/jsoup-1.24.1.jar -o "$work/parser.jar"
    mv "$work/parser.jar" "$parser"
fi
echo "fabbb4aaf7fb5340aed0613826ecd110427999d765d8e0367cedde2950d7097c  $parser" | sha256sum -c -
javac --release 11 -cp "$platform:$parser" -d "$work/classes" ./*.java
d8 --min-api 26 --lib "$platform" --output "$work" "$work"/classes/dk/w0bz/portrait/*.class "$parser"
aapt package -f -M AndroidManifest.xml -S res -A assets -I "$platform" -F "$work/raw.apk"
(cd "$work"; aapt add raw.apk classes.dex)
zipalign -f 4 "$work/raw.apk" build/portrait-lab-unsigned.apk
echo "Built build/portrait-lab-unsigned.apk"
