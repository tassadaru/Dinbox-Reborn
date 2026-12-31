# Building

## Requirements

* Linux, macOS or WSL with bash, Java 11+, GNU `patch`, `curl`, and `sha256sum`.
* The original **Dinbox 2.6.1** APK: `tv.dinboxtv.stb`, versionCode 2060100, SHA-256
  `301f8f5a23287a5d40c51f3c3f774768b437ceb307913f0e8f4182a739fdb0b9`.
  You can pull it from a device that has it with `adb shell pm path tv.dinboxtv.stb`, then
  `adb pull <path>`.
* A signing keystore. To create one:
  ```
  keytool -genkeypair -keystore dinbox-fix.jks -alias dinboxfix -keyalg RSA -keysize 2048 -validity 10000
  ```
  Keep it private and back it up. Future builds must use the **same key**, so that they update in
  place and keep the login.

## Build

```
KS_PASS=yourpass scripts/build.sh /path/to/Dinbox-2.6.1-original.apk dinbox-fix.jks dinboxfix
```

The first run downloads apktool 2.10.0 and uber-apk-signer 1.3.0 into `tools/`, which is
git-ignored. Then the script:

1. Checks the input SHA-256.
2. Decodes the APK with apktool.
3. Applies the patches in order: `patch/0001-exoplayer-default.diff` (resources),
   `0002-autoreconnect.smali.diff` (including `dinboxfix/AutoRecover.smali`),
   `0003-vlc-framerate.diff`, `0004-framerate-detection.diff`, `0005-audio-passthrough.diff`,
   `0006-surround-track.diff`, `0007-audiotrack-displaymode.diff`, `0008-exoplayer-main-vlc-fallback.diff`,
   `0009-hls-audio-tracks-vlc-fallback-fix.diff`, `0010-aspect-ratio-no-storage.diff`,
   `0011-local-favourites.diff`, `0012-self-update.diff` and `0013-frozen-stream-reconnect.diff`, then
   adds `patch/media3/classes2.dex` (Media3 + `dinboxfix.M3Player`, rebuilt by `scripts/build-media3.sh`)
   as `smali_classes2`, and replaces Dinbox's libVLC with libVLC 3.7.8 (`org.videolan.android:libvlc-all`,
   downloaded from Maven Central to `tools/` and SHA-256-checked; Java part `patch/libvlc/libvlc-3.7.8.dex`,
   rebuilt by `scripts/build-libvlc.sh`). Last comes `0014-hidden-interruptions.diff` (step 3d; it changes files in
   `smali_classes2`, sources `patch/Fix13.java`, `ListBridge.java`, `Load.java`, `Sessions.java`),
   then `0015-same-moment-audio-memory.diff` (step 3e; also `Seam.java`, `Grow.java`, `AudioMemory.java`, `AudioTee.java`). The Java sources of the added classes are `patch/FrameRate.java`,
   `patch/AudioTracks.java`, `patch/ExoPlay.java`, `patch/HlsTracks.java`, `patch/Aspect.java`,
   `patch/Favs.java`, `patch/FavsProvider.java`, `patch/Updater.java`, `patch/Dialogs.java`,
   `patch/Menus.java` and `patch/FrameCopy.java`; the page script is `patch/favs.js`
   (`assets/dinboxfix/favs.js` in the APK).
4. Sets versionCode 2060208 and versionName 2.6.1-fix14 (fix13 was 2060170; fix12 was 2060124: first fix12 build, films failed; 2060125: films fixed;
   2060126: best-resolution mode; 2060127: highest quality; 2060128: smooth 4K, no regular frame copies above 1080p).
5. Rebuilds with apktool.
6. Zipaligns and signs with v1, v2 and v3 signatures.

Output: `Dinbox-2.6.1-fix14.apk`.

Test the favourites logic without a TV: `node tests/favourites-sim.js` (25 simulated cases) and
`node tests/sync-sim.js` (the TV decides, the provider follows, 12 cases) and `node tests/remote-sim.js`
(hold-OK menus, remotes without Menu/⏪⏩, list and grid layouts, 32 cases) and
`node tests/freshlink-sim.js` (fresh stream links for the frozen-picture reconnect, 6 cases).

## Changing the patch

```
java -jar tools/apktool_2.10.0.jar d -o a original.apk      # pristine tree
cp -r a b                                                   # edit files under b/
diff -ruN a b > patch/0003-my-change.diff                    # add a patch line to build.sh
```

Bump `VERSION_CODE` and `VERSION_NAME` in `scripts/build.sh` for every release.

## Release notes

The GitHub release texts are generated, so every release lists what is new in it **and**
everything it includes from the earlier versions:

```
python3 scripts/release-notes.py        # writes docs/RELEASE-NOTES.md and docs/release-notes/fixN.md
```

To add a release, add its entry to the list `V` in `scripts/release-notes.py`, put the APK in
`releases/` and its checksum in `releases/SHA256SUMS`, and run the script. Then, on Windows, run
`scripts\Update-Release-Notes.bat`: it uses the GitHub CLI (`gh`) with your own login, shows the
releases it will update and asks before changing anything. Without `gh`: open each release on
GitHub, click **Edit**, and paste the matching `docs/release-notes/fixN.md`.

