#!/usr/bin/env bash
# Rebuilds patch/libvlc/libvlc-<version>.dex from the official libVLC for Android package
# (org.videolan.android:libvlc-all on Maven Central). scripts/build.sh then puts it into the APK as
# smali/org/videolan (replacing Dinbox's bundled libVLC 3.0.15 classes) together with the package's
# native libraries (libvlc.so, libvlcjni.so, libc++_shared.so for arm64-v8a and armeabi-v7a) and its
# lua/hrtfs assets. The Java classes and the native libraries must always come from the same package.
#
# The package's classes are Java 11 bytecode; ProGuard 7.6.1 backports them to Java 7, patch/libvlc/tools/NestFix.java
# opens the private members inner classes share (Java 11 nest access, which ART refuses)
# (https://github.com/Guardsquare/proguard/releases/tag/v7.6.1) and dx 30.0.2 makes an Android 5+ dex.
# Every libVLC method, field and interface Dinbox's own code (zu1, dinboxfix.*) uses was checked to exist
# with the same signature in 3.7.8. Dinbox already has libVLC's layouts and ids; patch/libvlc/R/*.smali
# maps libVLC's resource names to them.
#
# Usage: PROGUARD=.../proguard.jar ANDROID_JAR=.../android.jar DX=.../dx-30.0.2.jar ASM=<asm jars, :-separated> \
#        scripts/build-libvlc.sh [version]
set -euo pipefail
V=${1:-3.7.8}
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
W=$(mktemp -d); trap 'rm -rf "$W"' EXIT
: "${PROGUARD:?}" "${ANDROID_JAR:?}" "${DX:?}" "${ASM:?}"
AAR=$ROOT/tools/libvlc-all-$V.aar
[ -f "$AAR" ] || curl -fsSL -o "$AAR" "https://repo1.maven.org/maven2/org/videolan/android/libvlc-all/$V/libvlc-all-$V.aar"
echo "AAR sha1 $(sha1sum "$AAR" | cut -d' ' -f1) (compare with $V/libvlc-all-$V.aar.sha1 on Maven Central)"
echo "AAR sha256 $(sha256sum "$AAR" | cut -d' ' -f1) (put it in LIBVLC_AAR_SHA256 in scripts/build.sh)"
(cd "$W" && unzip -q "$AAR" classes.jar)
printf -- "-injars %s\n-outjars %s\n-libraryjars %s\n-target 7\n-dontshrink\n-dontoptimize\n-dontwarn\n-dontnote\n-ignorewarnings\n-dontobfuscate\n-keepattributes *\n" \
  "$W/classes.jar" "$W/vlc-7.jar" "$ANDROID_JAR" > "$W/vlc.pro"
java -jar "$PROGUARD" @"$W/vlc.pro"
mkdir -p "$W/tools" && javac -cp "$ASM" -d "$W/tools" "$ROOT/patch/media3/tools/Strip.java" "$ROOT/patch/media3/tools/Scan.java" "$ROOT/patch/libvlc/tools/NestFix.java"
# Java 11 nest-based private access (inner classes using each other's private members) -> package access, as Java 8 did
java -cp "$W/tools:$ASM" NestFix "$W/vlc-7.jar" "$W/vlc-7n.jar"
java -cp "$W/tools:$ASM" Strip "$W/vlc-7n.jar" "$W/vlc-7s.jar"
echo "static interface calls left (must be none):"; java -cp "$W/tools:$ASM" Scan "$W/vlc-7s.jar"
mkdir -p "$W/dex" && java -cp "$DX" com.android.dx.command.Main --dex --min-sdk-version=21 --output="$W/dex" "$W/vlc-7s.jar"
cp "$W/dex/classes.dex" "$ROOT/patch/libvlc/libvlc-$V.dex"
sha256sum "$ROOT/patch/libvlc/libvlc-$V.dex"
