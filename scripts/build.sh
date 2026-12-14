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
VERSION_NAME=2.6.1-fix12-vlc4-test
LIBVLC_VERSION=4.0.0-eap29
LIBVLC_AAR_SHA256=2033a8552d7c62c2c2deb52568c91ceb97378c532cdb69e9d457755654cbc727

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

echo "== 3c/6 libVLC $LIBVLC_VERSION (official org.videolan.android:libvlc-all from Maven Central)"
AAR=$TOOLS/libvlc-all-$LIBVLC_VERSION.aar
[ -f "$AAR" ] || curl -fsSL -o "$AAR" "https://repo1.maven.org/maven2/org/videolan/android/libvlc-all/$LIBVLC_VERSION/libvlc-all-$LIBVLC_VERSION.aar"
[ "$(sha256sum "$AAR" | cut -d' ' -f1)" = "$LIBVLC_AAR_SHA256" ] || { echo "libvlc-all AAR checksum mismatch"; exit 1; }
mkdir -p "$WORK/vlc" && (cd "$WORK/vlc" && unzip -q "$AAR" 'jni/*' 'assets/*')
for abi in arm64-v8a armeabi-v7a; do
  for so in libvlc.so libvlcjni.so libc++_shared.so; do cp "$WORK/vlc/jni/$abi/$so" "$WORK/src/lib/$abi/$so"; done
done
# x86/x86_64 are only for PCs and emulators (every Fire TV and Android TV box is ARM); dropping them keeps
# the APK under GitHub's 100 MB file limit with the larger libVLC 3.0.2x libraries.
rm -rf "$WORK/src/lib/x86" "$WORK/src/lib/x86_64"
rm -rf "$WORK/src/assets/lua" "$WORK/src/assets/hrtfs" && cp -r "$WORK/vlc/assets/lua" "$WORK/vlc/assets/hrtfs" "$WORK/src/assets/"
# Java side: the AAR's classes.jar converted for Android 5+ by scripts/build-libvlc.sh -> patch/libvlc/libvlc-$LIBVLC_VERSION.dex
cp "$ROOT/patch/libvlc/libvlc-$LIBVLC_VERSION.dex" "$WORK/vlc/classes.dex" && (cd "$WORK/vlc" && zip -q vlc.apk classes.dex)
java -jar "$APKTOOL" d -r -f -o "$WORK/vlc/out" "$WORK/vlc/vlc.apk" >/dev/null
rm -rf "$WORK/src/smali/org/videolan" && mv "$WORK/vlc/out/smali/org/videolan" "$WORK/src/smali/org/videolan"
cp "$ROOT"/patch/libvlc/R/*.smali "$WORK/src/smali/org/videolan/"
# Dinbox's libVLC build had MediaPlayer(ILibVLC, String); the official one has MediaPlayer(ILibVLC) -> dinboxfix.VlcCompat
cp "$ROOT/patch/libvlc/VlcCompat.smali" "$WORK/src/smali/dinboxfix/VlcCompat.smali"
Z=$WORK/src/smali/zu1.smali
OLD='invoke-direct {v2, v3, v1}, Lorg/videolan/libvlc/MediaPlayer;-><init>(Lorg/videolan/libvlc/interfaces/ILibVLC;Ljava/lang/String;)V'
[ "$(grep -cF "$OLD" "$Z")" = 1 ] && [ "$(grep -cF 'invoke-virtual {p1, v1}, Lorg/videolan/libvlc/MediaPlayer;->setMedia(' "$Z")" = 1 ] || { echo "zu1.smali: VLC hook points not found"; exit 1; }
python3 - "$Z" <<'PY'
import sys; p=sys.argv[1]; s=open(p).read()
s=s.replace("    new-instance v2, Lorg/videolan/libvlc/MediaPlayer;\n\n    sget-object v3, Lzu1;->z:Lorg/videolan/libvlc/LibVLC;\n\n    invoke-direct {v2, v3, v1}, Lorg/videolan/libvlc/MediaPlayer;-><init>(Lorg/videolan/libvlc/interfaces/ILibVLC;Ljava/lang/String;)V",
 "    sget-object v3, Lzu1;->z:Lorg/videolan/libvlc/LibVLC;\n\n    invoke-static {v3, v1}, Ldinboxfix/VlcCompat;->newPlayer(Lorg/videolan/libvlc/interfaces/ILibVLC;Ljava/lang/String;)Lorg/videolan/libvlc/MediaPlayer;\n\n    move-result-object v2",1)
s=s.replace("    invoke-virtual {p1, v1}, Lorg/videolan/libvlc/MediaPlayer;->setMedia(",
 "    invoke-static {v1}, Ldinboxfix/VlcCompat;->media(Lorg/videolan/libvlc/Media;)V\n\n    invoke-virtual {p1, v1}, Lorg/videolan/libvlc/MediaPlayer;->setMedia(",1)
assert "VlcCompat;->newPlayer" in s and "VlcCompat;->media" in s, "zu1 hook failed"
open(p,"w").write(s)
PY

case "$LIBVLC_VERSION" in 4.*)
  echo "== 3d/6 libVLC 4 track API: dinboxfix.Vlc4 (patch/libvlc4) answers Dinbox's libVLC 3 calls"
  mkdir -p "$WORK/v4" && cp "$ROOT/patch/libvlc4/vlc4-compat.dex" "$WORK/v4/classes.dex" && (cd "$WORK/v4" && zip -q v4.apk classes.dex)
  java -jar "$APKTOOL" d -r -f -o "$WORK/v4/out" "$WORK/v4/v4.apk" >/dev/null
  cp "$WORK/v4/out/smali/dinboxfix/Vlc4.smali" "$WORK/src/smali/dinboxfix/"
  cp "$WORK/v4/out/smali/org/videolan/libvlc/MediaPlayer\$TrackDescription.smali" "$WORK/src/smali/org/videolan/libvlc/"
  python3 "$ROOT/scripts/vlc4-rewrite.py" "$WORK/src"
  sed -i 's#^\(    invoke-direct {v0, p0}, Lorg/videolan/libvlc/MediaPlayer;-><init>(Lorg/videolan/libvlc/interfaces/ILibVLC;)V\)$#\1\n    sput-object v0, Ldinboxfix/Vlc4;->player:Lorg/videolan/libvlc/MediaPlayer;#' "$WORK/src/smali/dinboxfix/VlcCompat.smali"
  grep -q "Vlc4;->player" "$WORK/src/smali/dinboxfix/VlcCompat.smali" || { echo "VlcCompat: player hook missing"; exit 1; }
  ;;
esac
sed -i "s#player: VLC (libVLC [^)]*)#player: VLC (libVLC $LIBVLC_VERSION)#" "$WORK/src/smali/dinboxfix/VlcCompat.smali"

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
