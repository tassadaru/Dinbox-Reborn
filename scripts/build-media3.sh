#!/usr/bin/env bash
# Rebuilds patch/media3/classes2.dex: Media3 1.11.1 (ExoPlayer) + Guava + dinboxfix.M3Player, as one dex that
# loads on Android 5+ (dex 035). scripts/build.sh puts it into the APK as smali_classes2.
#
# Needs: git, JDK 17+ (javac/jar/java), dx 30.0.2 (dex-tools 2.4 lib/dx-30.0.2.jar), ASM 9 jars,
# ProGuard 7.6.1 (https://github.com/Guardsquare/proguard/releases/tag/v7.6.1), and Dinbox's own
# dinboxfix classes compiled (classes/ of the main patch build) for M3Player to link against.
#
# Steps:
#  1. sources from GitHub: androidx/media 1.11.1 (common, container, datasource, decoder, extractor, exoplayer,
#     exoplayer_hls), google/guava v33.3.1 (android flavour + failureaccess), google/error-prone and
#     google/j2objc annotations, typetools/checker-framework 3.13.0 checker-qual; android.jar API 36
#     (Reginer/aosp-android-jar); stubs/ for androidx.annotation, javax.annotation, kotlin annotations,
#     sun.misc.Unsafe (real one is in Android), ExifInterface (images only, not used for TV);
#  2. media3-1.11.1-dinbox.diff: every HLS audio language reaches the player (TsExtractor IDs per PID,
#     HlsSampleStreamWrapper own queue per extra audio stream); C.SUGGESTED_MAX_IPC_SIZE constant and two
#     Java 11+ calls replaced, so the dex loads on Android 5-7 too;
#  3. javac --release 8 -implicit:class starting from patch/M3Player.java (only what it reaches is compiled);
#  4. ProGuard -target 7: lambdas and default/static interface methods backported (ART has no LambdaMetafactory);
#  5. tools/Strip.java: drops class-retention annotations (dx can't parse some) and points Comparator.comparing,
#     Function.identity and Collector.of to dinboxfix.J8 (static interface methods need Android 7 otherwise);
#  6. dx --min-sdk-version=21 -> classes2.dex. ExoPlay.newExo uses it on Android 8+ only.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
W="${WORK:-/tmp/m3build}"
DX="${DX:-/opt/d2j/dex-tools-v2.4/lib/dx-30.0.2.jar}"
ASM="${ASM:-$(ls /opt/d2j/dex-tools-v2.4/lib/asm-*.jar | tr '\n' ':')}"
PROGUARD="${PROGUARD:?set PROGUARD to proguard-7.6.1/lib/proguard.jar}"
DINBOXFIX_CLASSES="${DINBOXFIX_CLASSES:?set DINBOXFIX_CLASSES to the compiled dinboxfix classes directory}"
mkdir -p "$W" && cd "$W"

clone() { [ -d "$1" ] || git clone -q --depth 1 ${3:+--branch "$3"} --filter=blob:none --sparse "$2" "$1"; (cd "$1" && git sparse-checkout set "${@:4}"); }
clone media https://github.com/androidx/media.git 1.11.1 libraries/common libraries/container libraries/datasource libraries/decoder libraries/extractor libraries/exoplayer libraries/exoplayer_hls
clone guava https://github.com/google/guava.git v33.3.1 android/guava/src futures/failureaccess/src
clone ep https://github.com/google/error-prone.git "" annotations/src/main/java
clone j2 https://github.com/google/j2objc.git "" annotations/src/main/java
clone cf https://github.com/typetools/checker-framework.git checker-framework-3.13.0 checker-qual/src/main/java
clone aj https://github.com/Reginer/aosp-android-jar.git "" android-36
(cd media && git checkout -- . && git apply "$ROOT/patch/media3/media3-1.11.1-dinbox.diff")
AJ="$W/aj/android-36/android.jar"

SP="$(ls -d media/libraries/*/src/main/java | tr '\n' ':')guava/android/guava/src:guava/futures/failureaccess/src:ep/annotations/src/main/java:j2/annotations/src/main/java:cf/checker-qual/src/main/java:$ROOT/patch/media3/stubs"
rm -rf stubcls cls && mkdir -p stubcls cls
javac --release 8 -nowarn -cp "$AJ" -d stubcls $(find "$ROOT/patch/media3/m3stubs" -name '*.java')
javac --release 8 -nowarn -proc:none -implicit:class -encoding UTF-8 -cp "$AJ:stubcls:$DINBOXFIX_CLASSES" -sourcepath "$SP" -d cls "$ROOT/patch/M3Player.java"
javac --release 8 -nowarn -cp "$AJ" -d cls "$ROOT/patch/media3/tools/J8.java"
rm -rf cls/sun
rm -f in.jar out7.jar out7s.jar && jar cf in.jar -C cls .
sed "s#IN.jar#$W/in.jar#; s#OUT.jar#$W/out7.jar#; s#aj/android-36/android.jar#$AJ#" "$ROOT/patch/media3/tools/proguard-backport.pro" > bp.pro
java -Xmx3g -jar "$PROGUARD" @bp.pro
mkdir -p tools && javac -cp "$ASM" -d tools "$ROOT/patch/media3/tools/Strip.java" "$ROOT/patch/media3/tools/Scan.java"
java -cp "tools:$ASM" Strip out7.jar out7s.jar
echo "static interface calls left (must be none):"; java -cp "tools:$ASM" Scan out7s.jar
rm -rf dex && mkdir dex && java -Xmx3g -cp "$DX" com.android.dx.command.Main --dex --min-sdk-version=21 --output="$W/dex" "$W/out7s.jar"
cp dex/classes.dex "$ROOT/patch/media3/classes2.dex"
sha256sum "$ROOT/patch/media3/classes2.dex"
