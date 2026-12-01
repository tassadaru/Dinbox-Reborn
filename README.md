# Dinbox Reborn: Dinbox 2.6.1-fix2 for Fire TV / Fire Stick

An unofficial patched build of the **Dinbox** IPTV app (`tv.dinboxtv.stb` 2.6.1) that fixes
playback problems on Amazon Fire TV devices.

**Download (stable):** [`releases/Dinbox-2.6.1-fix2.apk`](releases/Dinbox-2.6.1-fix2.apk)
(SHA-256 `91617b2cae0b304fc2d6230dd5d09b78fcbebbab1c9349427c60d78a1e94fab7`)

**Test build:** [`releases/Dinbox-2.6.1-fix3.apk`](releases/Dinbox-2.6.1-fix3.apk)
(SHA-256 `54ccbbbf68b2160cd4dab10124e0b1d570825ef5f8ce62d38ca1f4a1847a5958`). It switches to the
**VLC player** and **matches the TV's refresh rate to each stream** (see below). **It has not been
tested on a device yet.** It installs over fix2 and keeps the login; to go back to fix2 you must
uninstall first. Downloader link:
`https://github.com/tassadaru/Dinbox-Reborn/raw/main/releases/Dinbox-2.6.1-fix3.apk`

## What it fixes

| # | Problem in the original 2.6.1 | Fix |
|---|---|---|
| 1 | **Memory leak.** Live TV plays through Android's built-in player, which makes Fire OS's `mediaserver` grow by ~9 MB/min until Dinbox is killed. | Dinbox's own ExoPlayer is made the default player, and existing installs are switched to it on first start (`overrideActivePlayer`). |
| 2 | **Stream stops on a black screen.** When a stream fails (network drop, stalled server, "behind live window"), the app never retries; the picture stays black until you change channel. | **Auto-reconnect.** The app reconnects to the same channel by itself, exactly like a channel change. It waits 2, 4, 8, 16, 30, 30, 30 and 30 s between tries (up to 8 tries in 5 min), then shows the error as before. Changing channel or stopping playback cancels it. |
| 3 | **Thread leak.** Every buffering spell starts a new timer thread without stopping the previous one. | The previous timer is cancelled first. |

HTTP status errors (for example **402** when a stream link expires) are deliberately **not**
retried. The Dinbox portal already handles them by fetching a fresh link, and the picture comes
back in about 9 seconds.

### fix3 (test build): VLC player and frame-rate matching

* **VLC is the default player.** Dinbox already ships libVLC 3.0.15 (with FFmpeg, dav1d AV1,
  AC-3/E-AC-3, DTS, ...) but leaves it switched off. fix3 turns it on, with hardware decoding and
  VLC's software decoders as a fallback.
* **The TV follows the stream's real frame rate:**

  | Stream | TV refresh rate |
  |---|---|
  | 25 or 50 fps (PAL and SECAM) | 50 Hz |
  | 29.97 or 59.94 fps (NTSC) | 59.94 Hz |
  | 23.976 or 24 fps (film) | 24 Hz |

  The frame rate is read from the video VLC is actually decoding, so the TV follows the stream
  whatever the region.
  * Android 11+ (Fire OS 8, Google TV) uses `Surface.setFrameRate`. The TV's own setting decides
    whether it switches: on Fire TV, *Match Original Frame Rate*; on Google TV, *Match content
    frame rate*.
  * Fire OS 6/7 picks the matching display mode directly.
* Fixes the switch to **23.976 Hz on PAL channels**. That came from the ExoPlayer used by fix1/fix2,
  which now sends no frame-rate hints.
* Known limits:
  * HDR (HLG) passthrough with this VLC version depends on the device.
  * 4K AV1 on devices without AV1 hardware (e.g. Nvidia Shield) is decoded in software and is too
    slow.
  * Dolby AC-4 audio is not supported.
  * fix2's auto-reconnect covers the ExoPlayer path only. With VLC, VLC's own reconnect and
    Dinbox's retries apply.

Nothing else is changed. Compared with the original, only 6 methods changed and one small class
was added (`dinboxfix.AutoRecover`), plus the two resource values and the version number. See
[docs/TECHNICAL.md](docs/TECHNICAL.md).

## Compatibility

* Android 4.2+ (minSdk 17, targetSdk 33). That covers **every Fire OS from 3 to 8**: all Fire TV
  Sticks (1st gen to 4K Max 2nd gen), Fire TV boxes and Cubes, and Fire TV smart TVs (Toshiba,
  Insignia, Omni, ...).
* 32- and 64-bit ARM, plus x86/x86_64, all in one APK.
* Signed with APK signature schemes v1 (SHA-1), v2 and v3.

## Install

**New to this? Follow the step-by-step [beginner's install guide](installer/README.md).** It covers both
ways below, with every click spelled out.

**With a PC (Windows):** use [`installer/Install-Dinbox.bat`](installer/). It connects over the
network with adb, installs the app, and checks that ExoPlayer is in use.
See [installer/README.md](installer/README.md).

**Without a PC:** uninstall the existing Dinbox first, then sideload the APK with the *Downloader*
app.

Notes:
* This build is signed with a different key from the vendor's. If the **original** Dinbox is
  installed, it must be uninstalled first, so you will log in again.
* Builds signed with the same key update in place and keep the login.
* Vendor updates will not install over this build. If the vendor ships a fixed version,
  uninstall this one and install theirs.

## Check that it works

While a live channel is playing:

```
adb shell dumpsys media.player | grep -c connId   # 0 = ExoPlayer in use (no native MediaPlayer)
adb shell dumpsys meminfo mediaserver             # TOTAL stays a few MB
adb logcat -s DinboxFix                           # shows each auto-reconnect
```

Measured on 30 Nov 2026 over about 2 h of live TV on 3 devices (Fire OS 7 and 8): `mediaserver`
stayed flat at 2–7 MB, Dinbox memory was steady, and there were 0 native player sessions.

**Testing status:** fix 1 has been tested on Fire OS 7 and 8. Fixes 2 and 3 were checked
statically: the bytecode was compared and the signature verified. They have not been tested
on a device yet.

## Build it yourself

```
KS_PASS=yourpass scripts/build.sh Dinbox-2.6.1-original.apk your.jks youralias
```

The script decodes the original APK, applies [`patch/`](patch/), sets the version, rebuilds and
signs it. Every entry of its output is byte-identical to the released APK, except the signature.
See [docs/BUILD.md](docs/BUILD.md).

The original APK and any signing keys are **not** included in this repository.

## Disclaimer

Dinbox is the property of its vendor. This is an unofficial patch for personal use. It is not
affiliated with or endorsed by the vendor, and you use it at your own risk. The patched APK
contains no account data: everyone logs in with their own account.
