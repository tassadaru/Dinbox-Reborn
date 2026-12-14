#!/usr/bin/env bash
# Builds Dinbox 2.6.1-fix12 from the original Dinbox 2.6.1 APK (tv.dinboxtv.stb, versionCode 2060100).
#
# Usage:
#   KS_PASS=... scripts/build.sh <original-dinbox-2.6.1.apk> <keystore.jks> <key-alias> [out.apk]
#
# Needs: Java 11+, GNU patch, sha256sum, and two jars (downloaded to tools/ on first run):
#   apktool 2.10.0            https://github.com/iBotPeaches/Apktool
#   uber-apk-signer 1.3.0     https://github.com/patrickfav/uber-apk-signer  (zipalign + apksigner)
#
# Use your own keystore. An APK signed with a different key will not install over a build
# signed with another key (Android will ask you to uninstall first).
set -euo pipefail

ORIG_SHA256=301f8f5a23287a5d40c51f3c3f774768b437ceb307913f0e8f4182a739fdb0b9
VERSION_CODE=2060124
VERSION_NAME=2.6.1-fix12

[ $# -ge 3 ] || { sed -n '2,12p' "$0"; exit 2; }
IN=$(realpath "$1"); KS=$(realpath "$2"); ALIAS=$3
OUT=$(realpath -m "${4:-Dinbox-$VERSION_NAME.apk}")
: "${KS_PASS:?set KS_PASS to the keystore password (KEY_PASS too if the key password differs)}"
KEY_PASS=${KEY_PASS:-$KS_PASS}

ROOT=$(cd "$(dirname "$0")/.." && pwd)
TOOLS=$ROOT/tools; mkdir -p "$TOOLS"
APKTOOL=$TOOLS/apktool_2.10.0.jar
SIGNER=$TOOLS/uber-apk-signer-1.3.0.jar
[ -f "$APKTOOL" ] || curl -fsSL -o "$APKTOOL" https://github.com/iBotPeaches/Apktool/releases/download/v2.10.0/apktool_2.10.0.jar
[ -f "$SIGNER" ]  || curl -fsSL -o "$SIGNER"  https://github.com/patrickfav/uber-apk-signer/releases/download/v1.3.0/uber-apk-signer-1.3.0.jar

echo "== 1/6 check input"
got=$(sha256sum "$IN" | cut -d' ' -f1)
if [ "$got" != "$ORIG_SHA256" ]; then
  echo "WARNING: input SHA-256 is $got, expected the original Dinbox 2.6.1 ($ORIG_SHA256)."
  echo "         The patches were written for that exact build and may not apply."
fi

WORK=$(mktemp -d); trap 'rm -rf "$WORK"' EXIT
echo "== 2/6 decode"
java -jar "$APKTOOL" d -f -o "$WORK/src" "$IN" >/dev/null

echo "== 3/6 apply patches"
patch -d "$WORK/src" -p1 --forward --batch < "$ROOT/patch/0001-exoplayer-default.diff"
patch -d "$WORK/src" -p1 --forward --batch < "$ROOT/patch/0002-autoreconnect.smali.diff"
patch -d "$WORK/src" -p1 --forward --batch < "$ROOT/patch/0003-vlc-framerate.diff"
patch -d "$WORK/src" -p1 --forward --batch < "$ROOT/patch/0004-framerate-detection.diff"
patch -d "$WORK/src" -p1 --forward --batch < "$ROOT/patch/0005-audio-passthrough.diff"
patch -d "$WORK/src" -p1 --forward --batch < "$ROOT/patch/0006-surround-track.diff"
patch -d "$WORK/src" -p1 --forward --batch < "$ROOT/patch/0007-audiotrack-displaymode.diff"
patch -d "$WORK/src" -p1 --forward --batch < "$ROOT/patch/0008-exoplayer-main-vlc-fallback.diff"
patch -d "$WORK/src" -p1 --forward --batch < "$ROOT/patch/0009-hls-audio-tracks-vlc-fallback-fix.diff"
patch -d "$WORK/src" -p1 --forward --batch < "$ROOT/patch/0010-aspect-ratio-no-storage.diff"
patch -d "$WORK/src" -p1 --forward --batch < "$ROOT/patch/0011-local-favourites.diff"
patch -d "$WORK/src" -p1 --forward --batch < "$ROOT/patch/0012-self-update.diff"
patch -d "$WORK/src" -p1 --forward --batch < "$ROOT/patch/0013-frozen-stream-reconnect.diff"

echo "== 3b/6 Media3 player (patch/media3/classes2.dex -> smali_classes2)"
mkdir -p "$WORK/m3" && cp "$ROOT/patch/media3/classes2.dex" "$WORK/m3/classes.dex"
(cd "$WORK/m3" && rm -f m3.apk && zip -q m3.apk classes.dex)
java -jar "$APKTOOL" d -r -f -o "$WORK/m3/out" "$WORK/m3/m3.apk" >/dev/null
rm -rf "$WORK/src/smali_classes2" && mv "$WORK/m3/out/smali" "$WORK/src/smali_classes2"
grep -rl "Ldfxroot/" "$WORK/src/smali_classes2" | xargs -r sed -i 's#Ldfxroot/#L#g'

echo "== 4/6 set version $VERSION_NAME ($VERSION_CODE)"
sed -i "s/^  versionCode: .*/  versionCode: $VERSION_CODE/; s/^  versionName: .*/  versionName: $VERSION_NAME/" "$WORK/src/apktool.yml"

echo "== 5/6 build"
java -jar "$APKTOOL" b -o "$WORK/unsigned.apk" "$WORK/src" >/dev/null

echo "== 6/6 zipalign + sign (v1 + v2 + v3)"
java -jar "$SIGNER" -a "$WORK/unsigned.apk" -o "$WORK/signed" \
     --ks "$KS" --ksAlias "$ALIAS" --ksPass "$KS_PASS" --ksKeyPass "$KEY_PASS" >/dev/null
mv "$WORK"/signed/*.apk "$OUT"
echo "Built: $OUT"
sha256sum "$OUT"
