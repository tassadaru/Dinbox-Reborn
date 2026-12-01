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
3. Applies `patch/0001-exoplayer-default.diff` (resources) and
   `patch/0002-autoreconnect.smali.diff` (smali, including the new `dinboxfix/AutoRecover.smali`).
4. Sets versionCode 2060102 and versionName 2.6.1-fix2.
5. Rebuilds with apktool.
6. Zipaligns and signs with v1, v2 and v3 signatures.

Output: `Dinbox-2.6.1-fix2.apk`.

## Changing the patch

```
java -jar tools/apktool_2.10.0.jar d -o a original.apk      # pristine tree
cp -r a b                                                   # edit files under b/
diff -ruN a b > patch/0003-my-change.diff                    # add a patch line to build.sh
```

Bump `VERSION_CODE` and `VERSION_NAME` in `scripts/build.sh` for every release.
