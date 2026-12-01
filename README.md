# Dinbox Reborn: Dinbox for Fire TV / Fire Stick

An unofficial patched build of the **Dinbox** IPTV app (`tv.dinboxtv.stb` 2.6.1) that fixes
playback problems on Amazon Fire TV devices.

## Download

| Version | Download (click to save the APK) | |
|---|---|---|
| **2.6.1-fix8: latest** | [**⬇ Dinbox-2.6.1-fix8.apk**](https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix8/Dinbox-2.6.1-fix8.apk) | **ExoPlayer is the main player, VLC takes over on channels ExoPlayer can't play**; picks the audio track with the most channels your TV / soundbar can actually play (stereo if that's all it takes); frame-rate matching (50 Hz for European channels); Dolby passthrough; plus all earlier fixes |
| 2.6.1-fix7 | [⬇ Dinbox-2.6.1-fix7.apk](https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix7/Dinbox-2.6.1-fix7.apk) | VLC only; frame-rate switch and surround passthrough on Fire TV |
| 2.6.1-fix6 | [⬇ Dinbox-2.6.1-fix6.apk](https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix6/Dinbox-2.6.1-fix6.apk) | On Fire OS 8 the TV can stay at 60 Hz, and on every Fire TV the sound is stereo only (see fix7) |
| 2.6.1-fix5 | [⬇ Dinbox-2.6.1-fix5.apk](https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix5/Dinbox-2.6.1-fix5.apk) | Same as fix6, but channels with a stereo and a 5.1 track play the stereo one |
| 2.6.1-fix4 | [⬇ Dinbox-2.6.1-fix4.apk](https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix4/Dinbox-2.6.1-fix4.apk) | Without passthrough (surround is decoded, often to stereo on soundbars) |
| 2.6.1-fix3 | [⬇ Dinbox-2.6.1-fix3.apk](https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix3/Dinbox-2.6.1-fix3.apk) | Superseded: the frame-rate switch did not work on live channels (the TV stayed at 60 Hz) |
| 2.6.1-fix2: fallback | [⬇ Dinbox-2.6.1-fix2.apk](https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix2/Dinbox-2.6.1-fix2.apk) | ExoPlayer, auto-reconnect, memory-leak fix; no frame-rate matching, no passthrough |

**On the TV, with the Downloader app,** type:
```
https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix8/Dinbox-2.6.1-fix8.apk
```

* fix8 installs over any earlier Dinbox Reborn build and keeps the login.
* fix8 is brand new and still being tested. If it gives you trouble, uninstall it and install fix2
  (link above). You will log in again.
* For the TV to switch refresh rate, turn on its frame-rate setting: Fire TV *Settings > Display &
  Sounds > Display > Match Original Frame Rate*; Google TV *Match content frame rate*.
* For surround passthrough, set the device's surround option: Fire TV *Settings > Display & Sounds >
  Audio > Surround Sound* (*Best Available*); Google TV *Surround sound formats* (*Automatic*).
  *Stereo* or *Never* turns passthrough off.
* All releases are on the [Releases page](https://github.com/tassadaru/Dinbox-Reborn/releases).
  SHA-256 checksums are in [`releases/SHA256SUMS`](releases/SHA256SUMS).
* The full install guide for beginners is [here](installer/README.md).

## What it fixes

| # | Problem in the original 2.6.1 | Fix |
|---|---|---|
| 1 | **Memory leak.** Live TV plays through Android's built-in player, which makes Fire OS's `mediaserver` grow by ~9 MB/min until Dinbox is killed. | Dinbox's own ExoPlayer is made the default player, and existing installs are switched to it on first start (`overrideActivePlayer`). |
| 2 | **Stream stops on a black screen.** When a stream fails (network drop, stalled server, "behind live window"), the app never retries; the picture stays black until you change channel. | **Auto-reconnect.** The app reconnects to the same channel by itself, exactly like a channel change. It waits 2, 4, 8, 16, 30, 30, 30 and 30 s between tries (up to 8 tries in 5 min), then shows the error as before. Changing channel or stopping playback cancels it. |
| 3 | **Thread leak.** Every buffering spell starts a new timer thread without stopping the previous one. | The previous timer is cancelled first. |

HTTP status errors (for example **402** when a stream link expires) are deliberately **not**
retried. The Dinbox portal already handles them by fetching a fresh link, and the picture comes
back in about 9 seconds.

### fix5: surround sound passthrough

Dinbox's VLC player can send Dolby and DTS audio untouched over HDMI, but Dinbox never switched
this on. Channels with 5.1 therefore arrived as stereo on most soundbars (ARC carries only 2
channels of uncompressed audio), and Atmos was always lost. fix5 switches passthrough on:

* **Dolby Digital (AC-3), Dolby Digital Plus (E-AC-3, including Atmos), DTS, DTS-HD and Dolby
  TrueHD** go untouched to the TV, soundbar or AV receiver, which decodes them. This works over
  HDMI, ARC and eARC.
* Formats your device doesn't accept are decoded by VLC to up to 8 channels, as before.
* **Your device's own surround setting decides.** On Fire TV: *Settings > Display & Sounds > Audio
  > Surround Sound*. On Google TV: *Surround sound formats*. Set it to *Stereo* or *Never* and the
  app decodes to stereo as before.
* Limits:
  * Most Fire TVs don't pass DTS through; it is decoded to multichannel instead.
  * With passthrough, the volume is controlled by the TV, soundbar or receiver.
  * Dolby AC-4 is not supported by this VLC version, so it plays neither way.
* To check: the soundbar or receiver shows *Dolby Digital* / *DD+* / *Atmos* instead of *PCM*.
  `adb logcat -s DinboxFix` shows `audio passthrough enabled: true`.

### fix8: ExoPlayer first, VLC as fallback, best audio track for your speakers

* **ExoPlayer is the main player again** (it was in fix1/fix2). If ExoPlayer can't play a channel
  (it can't decode or read the stream, or none of its audio or video tracks is playable), that
  channel is replayed with **VLC** automatically. The next channel starts with ExoPlayer again.
  Dinbox's own player setting is no longer used: the portal kept restoring its saved choice.
* **Best audio track for what is connected.** When a channel starts, fix8 reads what the TV,
  soundbar or receiver accepts over HDMI (Dolby passthrough formats and the number of PCM
  channels) and plays the track with the most channels that actually reaches the speakers.
  If the output is stereo only, a real stereo track is preferred to a 5.1 one squeezed down
  to stereo. Turning the device's surround setting off (*Stereo* / *Never*) means stereo.
  * It never switches to a track labelled with another language.
  * A track you pick in Dinbox's audio menu always wins.
* **Dolby passthrough with ExoPlayer:** the device's own decoders and HDMI passthrough now come
  first, FFmpeg is only used for formats they can't play. (Dinbox preferred FFmpeg, which turned
  Dolby into PCM.)
* **Frame rate:** ExoPlayer's own refresh-rate hint is switched off (that was the 23.976 Hz on
  PAL channels of fix1/fix2). The same frame-rate matching as fix7 is used with both players.
  Tested on a Fire TV Stick 4K: a 25 fps channel switched the TV to 4K at 50 Hz.
* Everything is logged: `adb logcat -s DinboxFix` shows every audio track, what the output
  accepts, the track chosen and any switch to VLC.

### fix7: frame-rate switch and surround sound that really work on Fire TV

Testing fix6 on a Fire TV Stick 4K (Fire OS 8) showed two problems that also affected fix3 to fix6:

* **The TV stayed at 60 Hz.** Fire OS 8 ignores Android's `Surface.setFrameRate` hint, which fix3
  to fix6 relied on for Android 11+. fix7 also asks for the matching **display mode** directly,
  the way Amazon documents it (same resolution, a refresh rate that is an exact multiple of the
  stream's frame rate). Tested: a 25 fps channel switched the TV to **4K at 50 Hz**. On Google TV
  and other Android 11+ devices the `setFrameRate` hint is still sent too.
* **The sound was always stereo on Fire TV.** VLC has a built-in rule that sends audio on every
  Amazon device through OpenSL ES, which can only play stereo and cannot pass Dolby through. So
  the passthrough of fix5 and the 5.1 track of fix6 never reached the soundbar on a Fire TV.
  fix7 makes VLC use Android's normal audio output (AudioTrack) instead, which carries Dolby
  Digital / DD+ passthrough and multichannel PCM. Tested: playback now goes through AudioTrack.
  If you notice the sound out of sync with the picture, please report it; that is likely why VLC
  had that rule for old Fire TVs.

### fix6: play the 5.1 track automatically

Many channels (e.g. ProTV, HBO) carry a **stereo track first and a 5.1 Dolby track second**. Like
most players, VLC starts with the first one, so the soundbar stayed on *PCM* / stereo even with
passthrough on. Dinbox itself never picks the surround track.

* fix6 looks at the channel's audio tracks a few seconds after it starts. If another track **in
  the same language** has more channels, it switches to that one. At equal channels it prefers
  Dolby Digital Plus, then Dolby Digital, then DTS.
* **It never changes the language.** If, say, only the English original is 5.1 and the Romanian
  track is stereo, it stays on Romanian. You can still pick the English track in Dinbox's audio
  menu.
* Every track (codec, channels, language) and the formats your TV or soundbar accepts are written
  to the log: `adb logcat -s DinboxFix`.
* Limit: **AAC 5.1 cannot be passed through.** Only Dolby and DTS can. AAC 5.1 is decoded to
  multichannel audio, which reaches a soundbar as 5.1 over HDMI or eARC, but only as stereo over
  plain ARC. This VLC version cannot convert it to Dolby Digital on the fly.
### fix3 / fix4: VLC player and frame-rate matching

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
  * Since fix7, every Fire OS from 6 to 8 picks the matching display mode directly. Android 11+
    (Fire OS 8, Google TV) also gets the `Surface.setFrameRate` hint. The TV's own setting decides
    whether it switches: on Fire TV, *Match Original Frame Rate*; on Google TV, *Match content
    frame rate*.
* Fixes the switch to **23.976 Hz on PAL channels**. That came from the ExoPlayer used by fix1/fix2,
* **fix4:** fix3 left the TV at 60 Hz on live channels. libVLC only learns a live
  TS/HLS stream's frame rate after decoding starts, but fix3 asked once, too early, and libVLC's
  Java side then cached the empty answer. fix4 asks again over the first seconds, clearing that
  cache each time. If the stream still states no frame rate, fix4 **measures** it from the decoded
  frames (about 3 s) and snaps it to 23.976 / 25 / 29.97 / 50 / 59.94. Every step is logged:
  `adb logcat -s DinboxFix`.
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
