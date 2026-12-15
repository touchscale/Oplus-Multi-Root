#!/usr/bin/env bash
# Build the fixed Shizuku one-click APK for realme GT8 Pro (RMX5200),
# 6.12.69-android16-6-g5fd39602326e-ab16372235-4k.
# New package name avoids Oplus's reserved com.oplus.* shared-UID check.
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
SDK="${ANDROID_HOME:-/usr/lib/android-sdk}"
PLAT="${ANDROID_JAR:-/tmp/android-35/android.jar}"
# Debian aapt2 (Android 14) cannot parse platform-35 resources.arsc; link
# resources against API 23 (only system theme is referenced) while javac/D8
# use API 35 for the actual API surface.
RES_JAR="${RES_JAR:-/usr/lib/android-sdk/platforms/android-23/android.jar}"
SZ="${SHIZUKU_API_JAR:-/tmp/shz-api/classes.jar}"
PV="${SHIZUKU_PROVIDER_JAR:-/tmp/shz-prov/classes.jar}"
AAPT2="${AAPT2:-aapt2}"
APKSIGNER="${APKSIGNER:-apksigner}"
ZIPALIGN="${ZIPALIGN:-zipalign}"
JAVA_HOME="${JAVA_HOME:-/usr/lib/jvm/java-17-openjdk-arm64}"
JAVA="$JAVA_HOME/bin/java"
JAVAC="$JAVA_HOME/bin/javac"
KEYTOOL="$JAVA_HOME/bin/keytool"
D8_JAR="${D8_JAR:-/tmp/r8.jar}"
OUT="${OUT:-$ROOT/dist/CVE-99491-Root-RMX5200.apk}"
KS="$ROOT/apk/rmx5200.keystore"
B="$ROOT/apk/build"

export PATH="$JAVA_HOME/bin:$PATH"
for f in "$PLAT" "$RES_JAR" "$SZ" "$PV" "$D8_JAR"; do
  [ -f "$f" ] || { echo "missing: $f" >&2; exit 1; }
done
for t in "$AAPT2" "$APKSIGNER" "$ZIPALIGN" zip; do
  command -v "$t" >/dev/null || { echo "missing tool: $t" >&2; exit 1; }
done

rm -rf "$B"
mkdir -p "$B/classes" "$B/dexapp" "$B/dexshz" "$B/dexprov"

"$JAVAC" -source 8 -target 8 -nowarn -Xlint:-options \
  -bootclasspath "$PLAT" -classpath "$PLAT:$SZ:$PV" \
  -d "$B/classes" $(find "$ROOT/apk/src" -name '*.java')

"$JAVA" -cp "$D8_JAR" com.android.tools.r8.D8 --release --min-api 31 \
  --lib "$PLAT" --output "$B/dexapp" $(find "$B/classes" -name '*.class')
"$JAVA" -cp "$D8_JAR" com.android.tools.r8.D8 --release --min-api 31 \
  --lib "$PLAT" --output "$B/dexshz" "$SZ"
"$JAVA" -cp "$D8_JAR" com.android.tools.r8.D8 --release --min-api 31 \
  --lib "$PLAT" --output "$B/dexprov" "$PV"

"$AAPT2" link -o "$B/base.apk" \
  --manifest "$ROOT/apk/AndroidManifest.xml" \
  -I "$RES_JAR" --min-sdk-version 31 --target-sdk-version 35 \
  -A "$ROOT/apk/assets" --auto-add-overlay

cp "$B/dexapp/classes.dex" "$B/classes.dex"
cp "$B/dexshz/classes.dex" "$B/classes2.dex"
cp "$B/dexprov/classes.dex" "$B/classes3.dex"
(cd "$B" && zip -q "$B/base.apk" classes.dex classes2.dex classes3.dex)

"$ZIPALIGN" -f 4 "$B/base.apk" "$B/aligned.apk"

if [ ! -f "$KS" ]; then
  "$KEYTOOL" -genkeypair -keystore "$KS" -alias cve99491 -keyalg RSA \
    -keysize 2048 -validity 10000 -storepass android -keypass android \
    -dname "CN=CVE-99491 RMX5200,OU=Local,O=Local,L=Local,ST=Local,C=US" >/dev/null 2>&1
fi

mkdir -p "$(dirname "$OUT")"
"$APKSIGNER" sign --ks "$KS" --ks-key-alias cve99491 \
  --ks-pass pass:android --key-pass pass:android \
  --out "$OUT" "$B/aligned.apk"
"$APKSIGNER" verify --verbose --print-certs "$OUT" | head -12
echo "[+] $OUT"
