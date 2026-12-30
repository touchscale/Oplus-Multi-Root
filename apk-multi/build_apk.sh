#!/usr/bin/env bash
# Build "Oplus Multi Root": a minimal Shizuku front-end reusing Shark-en's
# native per-kernel runners for OnePlus / OPPO / realme kernel builds.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
APP="$ROOT/apk-multi"
PLAT="${ANDROID_JAR:-/tmp/android-35/android.jar}"
RES_JAR="${RES_JAR:-/usr/lib/android-sdk/platforms/android-23/android.jar}"
SZ="${SHIZUKU_API_JAR:-/tmp/shz-api/classes.jar}"
PV="${SHIZUKU_PROVIDER_JAR:-/tmp/shz-prov/classes.jar}"
XZ_JAR="${XZ_JAR:-$APP/libs/xz-1.9.jar}"
BZ2_JAR="${BZ2_JAR:-$APP/libs/bzip2-lite.jar}"
AAPT2="${AAPT2:-aapt2}"
APKSIGNER="${APKSIGNER:-apksigner}"
ZIPALIGN="${ZIPALIGN:-zipalign}"
JAVA_HOME="${JAVA_HOME:-/usr/lib/jvm/java-17-openjdk-arm64}"
JAVA="$JAVA_HOME/bin/java"; JAVAC="$JAVA_HOME/bin/javac"; KEYTOOL="$JAVA_HOME/bin/keytool"
D8_JAR="${D8_JAR:-/tmp/r8.jar}"
VERSION_NAME="$(sed -n 's/.*android:versionName="\([^"]*\)".*/\1/p' "$APP/AndroidManifest.xml" | head -1)"
[ -n "$VERSION_NAME" ] || VERSION_NAME="unknown"
OUT="${OUT:-$ROOT/dist/Oplus Root_${VERSION_NAME}.apk}"
KS="${KS:-$APP/multi.keystore}"
KS_PASS="${KS_PASS:-android}"
KEY_PASS="${KEY_PASS:-android}"
KEY_ALIAS="${KEY_ALIAS:-multi}"
B="$APP/build"
export PATH="$JAVA_HOME/bin:$PATH"

for f in "$PLAT" "$RES_JAR" "$SZ" "$PV" "$D8_JAR" "$XZ_JAR" "$BZ2_JAR"; do
  [ -f "$f" ] || { echo "missing: $f" >&2; exit 1; }
done

rm -rf "$B"; mkdir -p "$B/classes" "$B/dexapp" "$B/dexshz" "$B/dexprov" "$B/res"
"$JAVAC" -source 8 -target 8 -nowarn -Xlint:-options \
  -bootclasspath "$PLAT" -classpath "$PLAT:$SZ:$PV:$XZ_JAR:$BZ2_JAR" \
  -d "$B/classes" $(find "$APP/src" -name '*.java')
"$JAVA" -cp "$D8_JAR" com.android.tools.r8.D8 --release --min-api 31 \
  --lib "$PLAT" --output "$B/dexapp" $(find "$B/classes" -name '*.class')
"$JAVA" -cp "$D8_JAR" com.android.tools.r8.D8 --release --min-api 31 \
  --lib "$PLAT" --output "$B/dexshz" "$SZ"
"$JAVA" -cp "$D8_JAR" com.android.tools.r8.D8 --release --min-api 31 \
  --lib "$PLAT" --output "$B/dexprov" "$PV"
mkdir -p "$B/dexxz"
"$JAVA" -cp "$D8_JAR" com.android.tools.r8.D8 --release --min-api 31 \
  --lib "$PLAT" --output "$B/dexxz" "$XZ_JAR" "$BZ2_JAR"

"$AAPT2" compile --dir "$APP/res" -o "$B/res.zip"
"$AAPT2" link -o "$B/base.apk" --manifest "$APP/AndroidManifest.xml" \
  -I "$RES_JAR" -R "$B/res.zip" -A "$APP/assets" --min-sdk-version 31 --target-sdk-version 35
cp "$B/dexapp/classes.dex" "$B/classes.dex"
cp "$B/dexshz/classes.dex" "$B/classes2.dex"
cp "$B/dexprov/classes.dex" "$B/classes3.dex"
cp "$B/dexxz/classes.dex" "$B/classes4.dex"
(cd "$B" && zip -q "$B/base.apk" classes.dex classes2.dex classes3.dex classes4.dex)
mkdir -p "$B/stage/lib/arm64-v8a"
cp "$APP"/jniLibs/arm64-v8a/*.so "$B/stage/lib/arm64-v8a/"
(cd "$B/stage" && zip -q -r "$B/base.apk" lib)
"$ZIPALIGN" -f 4 "$B/base.apk" "$B/aligned.apk"
if [ ! -f "$KS" ]; then
  "$KEYTOOL" -genkeypair -keystore "$KS" -alias "$KEY_ALIAS" -keyalg RSA -keysize 2048 \
    -validity 10000 -storepass "$KS_PASS" -keypass "$KEY_PASS" \
    -dname "CN=Oplus Multi Root,OU=Local,O=Local,L=Local,ST=Local,C=US" >/dev/null 2>&1
fi
mkdir -p "$(dirname "$OUT")"
"$APKSIGNER" sign --ks "$KS" --ks-key-alias "$KEY_ALIAS" \
  --ks-pass "pass:$KS_PASS" --key-pass "pass:$KEY_PASS" \
  --out "$OUT" "$B/aligned.apk"
"$APKSIGNER" verify --verbose --print-certs "$OUT" | head -10
echo "[+] $OUT"
