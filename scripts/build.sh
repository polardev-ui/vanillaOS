#!/usr/bin/env bash
# Builds dist/vanillaOS.apk with the raw SDK tools (no Gradle).
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
SDK="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-$HOME/Library/Android/sdk}}"
BT="$(ls -d "$SDK"/build-tools/* | sort -V | tail -1)"
JAR="$SDK/platforms/android-34/android.jar"; [ -f "$JAR" ] || JAR="$(ls "$SDK"/platforms/*/android.jar | sort -V | tail -1)"
JAVAC=javac; [ -x /opt/local/Library/Java/JavaVirtualMachines/openjdk11/Contents/Home/bin/javac ] && JAVAC=/opt/local/Library/Java/JavaVirtualMachines/openjdk11/Contents/Home/bin/javac
O="$ROOT/build"; rm -rf "$O"; mkdir -p "$O/gen" "$O/cls" "$ROOT/dist" "$ROOT/keystore"
"$BT/aapt2" compile --dir "$ROOT/app/res" -o "$O/res.zip"
"$BT/aapt2" link -o "$O/base.apk" -I "$JAR" --manifest "$ROOT/app/AndroidManifest.xml" "$O/res.zip" --java "$O/gen" --min-sdk-version 25 --target-sdk-version 28
V="$ROOT/vendor"; CP="$JAR"; for j in "$V"/libs/*.jar; do [ -f "$j" ] && CP="$CP:$j"; done
"$JAVAC" -nowarn --release 8 -encoding UTF-8 -classpath "$CP" -d "$O/cls" $(find "$ROOT/app/src" "$O/gen" -name '*.java') || { echo "javac failed"; exit 1; }
"$BT/d8" --release --min-api 25 --lib "$JAR" --output "$O" $(find "$O/cls" -name '*.class') $(ls "$V"/libs/*.jar 2>/dev/null)
cp "$O/base.apk" "$O/u.apk"; (cd "$O" && zip -q u.apk classes*.dex)
if [ -d "$V/jni" ]; then mkdir -p "$O/n/lib"; cp -R "$V/jni/" "$O/n/lib/"; (cd "$O/n" && zip -q -r ../u.apk lib); fi
"$BT/zipalign" -f -p 4 "$O/u.apk" "$O/a.apk"
KS="$ROOT/keystore/vanilla.jks"
[ -f "$KS" ] || keytool -genkeypair -keystore "$KS" -storepass vanillaos -keypass vanillaos -alias vanilla -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=vanillaOS, O=Josh Clark" >/dev/null 2>&1
"$BT/apksigner" sign --ks "$KS" --ks-pass pass:vanillaos --key-pass pass:vanillaos --out "$ROOT/dist/vanillaOS.apk" "$O/a.apk"
echo "Built $ROOT/dist/vanillaOS.apk ($(du -h "$ROOT/dist/vanillaOS.apk" | cut -f1))"
