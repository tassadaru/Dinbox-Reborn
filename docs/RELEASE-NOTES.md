# Release notes

The text of every GitHub release, newest first. Each release lists **what is new in it and everything it includes from the earlier versions**, so the notes add up: the latest release describes the whole app.
Generated from one list by `scripts/release-notes.py`; one file per release is in [`docs/release-notes/`](release-notes/). To put them on the GitHub release pages, run [`scripts/Update-Release-Notes.bat`](../scripts/Update-Release-Notes.bat) (uses your own GitHub login), or open each release, click **Edit** and paste the text.

---

## v2.6.1-fix10

**Dinbox Reborn 2.6.1-fix10: Aspect ratio that works, Fit by default, no media access** · versionCode 2060110 · 5 Dec 2026 · status: latest; tested on Fire OS 8

## Downloader code: **2480019**

On a Fire TV / Fire Stick or Google TV / Android TV: open the **Downloader** app, type **2480019** and press **Go**, then **Install**.

### New in fix10
* **The same five aspect options with ExoPlayer and VLC, live and VOD:** Fit (default; original shape, black bars), Zoom (fills the screen, crops the edges; zooms in by 4/3 when the picture already fills it), Fill (stretch), 16:9 and 4:3.
* Fixed: options doing nothing on VLC, options stacking, the choice forgotten at every channel change, no 4:3 on ExoPlayer, and VLC forcing 16:9 on every picture.
* **Fit is the default** everywhere, including the small preview window; your choice is kept across channels, VODs and restarts.
* **No access to photos and media:** the app no longer asks, and updating removes the access where it was allowed. A device that answered Allow before may get a new device ID and have to log in again.
* Tested on a Fire TV Stick 4K: live and VOD, with ExoPlayer and VLC.

### Also included (everything from the earlier versions)
* fix9: **All audio tracks in the sound menu** on HLS channels, and the **switch to VLC really works** (sound on Eurosport 4K and other channels ExoPlayer can't play).
* fix8: **ExoPlayer first, VLC as automatic fallback**, and the audio track with the most channels your speakers can actually play.
* fix7: **Works on Fire TV / Fire OS 8:** the TV really switches refresh rate (display mode), and Dolby / 5.1 really reach the soundbar (VLC used stereo-only output on Amazon devices).
* fix6: **5.1 track chosen automatically** when a channel also has a stereo track in the same language.
* fix5: **Surround passthrough:** Dolby Digital, Dolby Digital Plus (Atmos), DTS, DTS-HD and TrueHD go untouched to the TV / soundbar / receiver.
* fix4: **Frame-rate matching that works on live channels:** retries until the stream's frame rate is known, or measures it.
* fix3: **VLC player and frame-rate matching:** the TV follows the channel (25/50 fps -> 50 Hz, NTSC -> 59.94 Hz, film -> 24 Hz); no more 23.976 Hz on PAL channels.
* fix2: **Auto-reconnect:** after a network hiccup the picture comes back by itself instead of staying black; thread-leak fix while buffering.
* fix1: **Memory-leak fix:** ExoPlayer instead of Android's built-in player, which made Fire OS's `mediaserver` grow ~9 MB/min until Dinbox was killed.

### Install
* **New to this?** Follow the [step-by-step guide for beginners](https://github.com/tassadaru/Dinbox-Reborn/blob/main/installer/README.md) (Fire TV, Google TV / Android TV / Nvidia Shield, or a Windows PC).
* On the TV, in the **Downloader** app, type the code **2480019** and press **Go**. Or type the full address:
  ```
  https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix10/Dinbox-2.6.1-fix10.apk
  ```
* Installs on top of any older Dinbox Reborn and keeps the login. Coming from the official Dinbox: uninstall it first (you log in again). Going back to an older version: uninstall first.
* Turn on your TV's *Match frame rate* and *Surround sound* settings: see the [settings table](https://github.com/tassadaru/Dinbox-Reborn#settings-on-your-tv-for-the-best-picture-and-sound).

SHA-256 of `Dinbox-2.6.1-fix10.apk`: `386536c04f112e5f0c0d21c3a91495e027542834da3f4bf11b6e1196739b1393`

Full history: [CHANGELOG](https://github.com/tassadaru/Dinbox-Reborn/blob/main/CHANGELOG.md)

---

## v2.6.1-fix9

> A newer version is available: **[latest release](https://github.com/tassadaru/Dinbox-Reborn/releases/latest)**. This page is kept so every version stays downloadable.

**Dinbox Reborn 2.6.1-fix9: All audio tracks in the menu, sound on Eurosport 4K** · versionCode 2060109 · 1 Dec 2026 · status: superseded by fix10 (aspect ratio broken)

## Downloader code: **8127283**

On a Fire TV / Fire Stick or Google TV / Android TV: open the **Downloader** app, type **8127283** and press **Go**, then **Install**.

### New in fix9
* **The sound menu has every audio track again.** On HLS channels ExoPlayer kept only one audio track per format, so the menu had nothing to choose. Now every track is there; the automatic best choice still happens, and you can always pick another.
* **Sound on Eurosport 4K** (MP2 audio, which ExoPlayer can't decode on Fire TV): the automatic switch to VLC from fix8 never triggered; it does now. Tested: Eurosport 4K plays with sound through VLC (English, Romanian selectable) at 4K 50 Hz.
* The log lists every track, player state and error: `adb logcat -s DinboxFix`.
* Known problem: the aspect-ratio options didn't work properly with either player (fixed in fix10).

### Also included (everything from the earlier versions)
* fix8: **ExoPlayer first, VLC as automatic fallback**, and the audio track with the most channels your speakers can actually play.
* fix7: **Works on Fire TV / Fire OS 8:** the TV really switches refresh rate (display mode), and Dolby / 5.1 really reach the soundbar (VLC used stereo-only output on Amazon devices).
* fix6: **5.1 track chosen automatically** when a channel also has a stereo track in the same language.
* fix5: **Surround passthrough:** Dolby Digital, Dolby Digital Plus (Atmos), DTS, DTS-HD and TrueHD go untouched to the TV / soundbar / receiver.
* fix4: **Frame-rate matching that works on live channels:** retries until the stream's frame rate is known, or measures it.
* fix3: **VLC player and frame-rate matching:** the TV follows the channel (25/50 fps -> 50 Hz, NTSC -> 59.94 Hz, film -> 24 Hz); no more 23.976 Hz on PAL channels.
* fix2: **Auto-reconnect:** after a network hiccup the picture comes back by itself instead of staying black; thread-leak fix while buffering.
* fix1: **Memory-leak fix:** ExoPlayer instead of Android's built-in player, which made Fire OS's `mediaserver` grow ~9 MB/min until Dinbox was killed.

### Install
* **New to this?** Follow the [step-by-step guide for beginners](https://github.com/tassadaru/Dinbox-Reborn/blob/main/installer/README.md) (Fire TV, Google TV / Android TV / Nvidia Shield, or a Windows PC).
* On the TV, in the **Downloader** app, type the code **8127283** and press **Go**. Or type the full address:
  ```
  https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix9/Dinbox-2.6.1-fix9.apk
  ```
* Installs on top of any older Dinbox Reborn and keeps the login. Coming from the official Dinbox: uninstall it first (you log in again). Going back to an older version: uninstall first.
* Turn on your TV's *Match frame rate* and *Surround sound* settings: see the [settings table](https://github.com/tassadaru/Dinbox-Reborn#settings-on-your-tv-for-the-best-picture-and-sound).

SHA-256 of `Dinbox-2.6.1-fix9.apk`: `9d283faf40cfa3aeb3d79d83694b40f7fd482602cc9fa6483ab77277d0b1a3fc`

Full history: [CHANGELOG](https://github.com/tassadaru/Dinbox-Reborn/blob/main/CHANGELOG.md)

---

## v2.6.1-fix8

> A newer version is available: **[latest release](https://github.com/tassadaru/Dinbox-Reborn/releases/latest)**. This page is kept so every version stays downloadable.

**Dinbox Reborn 2.6.1-fix8: ExoPlayer first, VLC fallback, best audio track** · versionCode 2060108 · 1 Dec 2026 · status: superseded by fix9 (the VLC fallback never triggered)

## Downloader code: **7533711**

On a Fire TV / Fire Stick or Google TV / Android TV: open the **Downloader** app, type **7533711** and press **Go**, then **Install**.

### New in fix8
* **ExoPlayer is the main player; VLC takes over by itself** on a channel ExoPlayer can't play (decoder or stream-format error, or no playable audio/video track). The next channel starts with ExoPlayer again.
* **Best audio track for what is connected:** reads what the TV / soundbar / receiver accepts over HDMI (Dolby passthrough formats, number of PCM channels) and plays the track with the most channels that actually reaches the speakers; a real stereo track on stereo outputs. Never changes the language; your own pick in Dinbox's audio menu wins.
* **Dolby passthrough with ExoPlayer:** the device's decoders and HDMI passthrough come first, FFmpeg only as backup (it turned Dolby into PCM).
* **Frame-rate matching with both players;** ExoPlayer's own wrong hint (23.976 Hz) is switched off. Tested: 25 fps channel -> 4K at 50 Hz.
* Dinbox's own player setting is no longer used (the portal kept restoring its saved choice).
* Known problems: the switch to VLC never happened (no sound on Eurosport 4K), and HLS channels showed only one audio track (both fixed in fix9).

### Also included (everything from the earlier versions)
* fix7: **Works on Fire TV / Fire OS 8:** the TV really switches refresh rate (display mode), and Dolby / 5.1 really reach the soundbar (VLC used stereo-only output on Amazon devices).
* fix6: **5.1 track chosen automatically** when a channel also has a stereo track in the same language.
* fix5: **Surround passthrough:** Dolby Digital, Dolby Digital Plus (Atmos), DTS, DTS-HD and TrueHD go untouched to the TV / soundbar / receiver.
* fix4: **Frame-rate matching that works on live channels:** retries until the stream's frame rate is known, or measures it.
* fix3: **VLC player and frame-rate matching:** the TV follows the channel (25/50 fps -> 50 Hz, NTSC -> 59.94 Hz, film -> 24 Hz); no more 23.976 Hz on PAL channels.
* fix2: **Auto-reconnect:** after a network hiccup the picture comes back by itself instead of staying black; thread-leak fix while buffering.
* fix1: **Memory-leak fix:** ExoPlayer instead of Android's built-in player, which made Fire OS's `mediaserver` grow ~9 MB/min until Dinbox was killed.

### Install
* **New to this?** Follow the [step-by-step guide for beginners](https://github.com/tassadaru/Dinbox-Reborn/blob/main/installer/README.md) (Fire TV, Google TV / Android TV / Nvidia Shield, or a Windows PC).
* On the TV, in the **Downloader** app, type the code **7533711** and press **Go**. Or type the full address:
  ```
  https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix8/Dinbox-2.6.1-fix8.apk
  ```
* Installs on top of any older Dinbox Reborn and keeps the login. Coming from the official Dinbox: uninstall it first (you log in again). Going back to an older version: uninstall first.
* Turn on your TV's *Match frame rate* and *Surround sound* settings: see the [settings table](https://github.com/tassadaru/Dinbox-Reborn#settings-on-your-tv-for-the-best-picture-and-sound).

SHA-256 of `Dinbox-2.6.1-fix8.apk`: `7e8d22f916e4508449468165bf88c041545ac9b1c1d4799bc40da68ac5b928b6`

Full history: [CHANGELOG](https://github.com/tassadaru/Dinbox-Reborn/blob/main/CHANGELOG.md)

---

## v2.6.1-fix7

> A newer version is available: **[latest release](https://github.com/tassadaru/Dinbox-Reborn/releases/latest)**. This page is kept so every version stays downloadable.

**Dinbox Reborn 2.6.1-fix7: Frame rate and surround that work on Fire TV** · versionCode 2060107 · 1 Dec 2026 · status: last VLC-only version; tested on Fire OS 8

## Downloader code: **4194790**

On a Fire TV / Fire Stick or Google TV / Android TV: open the **Downloader** app, type **4194790** and press **Go**, then **Install**.

### New in fix7
* **Refresh-rate switch on Fire OS 8:** Fire OS ignored the frame-rate hint; fix7 asks for the matching display mode directly (Amazon's method). Tested: 25 fps channel -> 4K at 50 Hz.
* **Surround on Fire TV:** VLC used stereo-only OpenSL ES on every Amazon device, so passthrough and 5.1 never reached the soundbar. fix7 uses Android's normal audio output (AudioTrack). Tested on a Fire TV Stick 4K.

### Also included (everything from the earlier versions)
* fix6: **5.1 track chosen automatically** when a channel also has a stereo track in the same language.
* fix5: **Surround passthrough:** Dolby Digital, Dolby Digital Plus (Atmos), DTS, DTS-HD and TrueHD go untouched to the TV / soundbar / receiver.
* fix4: **Frame-rate matching that works on live channels:** retries until the stream's frame rate is known, or measures it.
* fix3: **VLC player and frame-rate matching:** the TV follows the channel (25/50 fps -> 50 Hz, NTSC -> 59.94 Hz, film -> 24 Hz); no more 23.976 Hz on PAL channels.
* fix2: **Auto-reconnect:** after a network hiccup the picture comes back by itself instead of staying black; thread-leak fix while buffering.
* fix1: **Memory-leak fix:** ExoPlayer instead of Android's built-in player, which made Fire OS's `mediaserver` grow ~9 MB/min until Dinbox was killed.

### Install
* **New to this?** Follow the [step-by-step guide for beginners](https://github.com/tassadaru/Dinbox-Reborn/blob/main/installer/README.md) (Fire TV, Google TV / Android TV / Nvidia Shield, or a Windows PC).
* On the TV, in the **Downloader** app, type the code **4194790** and press **Go**. Or type the full address:
  ```
  https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix7/Dinbox-2.6.1-fix7.apk
  ```
* Installs on top of any older Dinbox Reborn and keeps the login. Coming from the official Dinbox: uninstall it first (you log in again). Going back to an older version: uninstall first.
* Turn on your TV's *Match frame rate* and *Surround sound* settings: see the [settings table](https://github.com/tassadaru/Dinbox-Reborn#settings-on-your-tv-for-the-best-picture-and-sound).

SHA-256 of `Dinbox-2.6.1-fix7.apk`: `cebd9446f83f6b596a5c8c83a2b3f5744531bddc92510f0a34e303096f68b715`

Full history: [CHANGELOG](https://github.com/tassadaru/Dinbox-Reborn/blob/main/CHANGELOG.md)

---

## v2.6.1-fix6

> A newer version is available: **[latest release](https://github.com/tassadaru/Dinbox-Reborn/releases/latest)**. This page is kept so every version stays downloadable.

**Dinbox Reborn 2.6.1-fix6: 5.1 track chosen automatically** · versionCode 2060106 · 1 Dec 2026 · status: superseded by fix7

## Downloader code: **4293104**

On a Fire TV / Fire Stick or Google TV / Android TV: open the **Downloader** app, type **4293104** and press **Go**, then **Install**.

### New in fix6
* A few seconds after a channel starts, if another audio track **in the same language** has more channels (5.1 vs stereo), it is played instead. Dolby Digital Plus > Dolby Digital > DTS at equal channels. The language never changes.
* Every audio track and what the TV / soundbar accepts is logged.
* Known problems: on Fire TV still stereo only, and on Fire OS 8 the TV can stay at 60 Hz (both fixed in fix7).

### Also included (everything from the earlier versions)
* fix5: **Surround passthrough:** Dolby Digital, Dolby Digital Plus (Atmos), DTS, DTS-HD and TrueHD go untouched to the TV / soundbar / receiver.
* fix4: **Frame-rate matching that works on live channels:** retries until the stream's frame rate is known, or measures it.
* fix3: **VLC player and frame-rate matching:** the TV follows the channel (25/50 fps -> 50 Hz, NTSC -> 59.94 Hz, film -> 24 Hz); no more 23.976 Hz on PAL channels.
* fix2: **Auto-reconnect:** after a network hiccup the picture comes back by itself instead of staying black; thread-leak fix while buffering.
* fix1: **Memory-leak fix:** ExoPlayer instead of Android's built-in player, which made Fire OS's `mediaserver` grow ~9 MB/min until Dinbox was killed.

### Install
* **New to this?** Follow the [step-by-step guide for beginners](https://github.com/tassadaru/Dinbox-Reborn/blob/main/installer/README.md) (Fire TV, Google TV / Android TV / Nvidia Shield, or a Windows PC).
* On the TV, in the **Downloader** app, type the code **4293104** and press **Go**. Or type the full address:
  ```
  https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix6/Dinbox-2.6.1-fix6.apk
  ```
* Installs on top of any older Dinbox Reborn and keeps the login. Coming from the official Dinbox: uninstall it first (you log in again). Going back to an older version: uninstall first.
* Turn on your TV's *Match frame rate* and *Surround sound* settings: see the [settings table](https://github.com/tassadaru/Dinbox-Reborn#settings-on-your-tv-for-the-best-picture-and-sound).

SHA-256 of `Dinbox-2.6.1-fix6.apk`: `eca08f06b3fcb038d7bc68f8a10c60cf99549311b409b6fb1c66f72922cd855d`

Full history: [CHANGELOG](https://github.com/tassadaru/Dinbox-Reborn/blob/main/CHANGELOG.md)

---

## v2.6.1-fix5

> A newer version is available: **[latest release](https://github.com/tassadaru/Dinbox-Reborn/releases/latest)**. This page is kept so every version stays downloadable.

**Dinbox Reborn 2.6.1-fix5: Surround sound passthrough** · versionCode 2060105 · 1 Dec 2026 · status: superseded

## Downloader code: **1307992**

On a Fire TV / Fire Stick or Google TV / Android TV: open the **Downloader** app, type **1307992** and press **Go**, then **Install**.

### New in fix5
* **Surround passthrough** with VLC: Dolby Digital (AC-3), Dolby Digital Plus (E-AC-3, incl. Atmos), DTS, DTS-HD and Dolby TrueHD go untouched to the TV, soundbar or receiver; other formats are decoded to up to 8 channels.
* The device's own surround setting decides (*Stereo* / *Never* = stereo).
* Known problem: on Fire TV the sound was still stereo (fixed in fix7).

### Also included (everything from the earlier versions)
* fix4: **Frame-rate matching that works on live channels:** retries until the stream's frame rate is known, or measures it.
* fix3: **VLC player and frame-rate matching:** the TV follows the channel (25/50 fps -> 50 Hz, NTSC -> 59.94 Hz, film -> 24 Hz); no more 23.976 Hz on PAL channels.
* fix2: **Auto-reconnect:** after a network hiccup the picture comes back by itself instead of staying black; thread-leak fix while buffering.
* fix1: **Memory-leak fix:** ExoPlayer instead of Android's built-in player, which made Fire OS's `mediaserver` grow ~9 MB/min until Dinbox was killed.

### Install
* **New to this?** Follow the [step-by-step guide for beginners](https://github.com/tassadaru/Dinbox-Reborn/blob/main/installer/README.md) (Fire TV, Google TV / Android TV / Nvidia Shield, or a Windows PC).
* On the TV, in the **Downloader** app, type the code **1307992** and press **Go**. Or type the full address:
  ```
  https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix5/Dinbox-2.6.1-fix5.apk
  ```
* Installs on top of any older Dinbox Reborn and keeps the login. Coming from the official Dinbox: uninstall it first (you log in again). Going back to an older version: uninstall first.
* Turn on your TV's *Match frame rate* and *Surround sound* settings: see the [settings table](https://github.com/tassadaru/Dinbox-Reborn#settings-on-your-tv-for-the-best-picture-and-sound).

SHA-256 of `Dinbox-2.6.1-fix5.apk`: `73aece11ebd1d6fecac356f84be325e57e5f458afc9ee636227c07b75b4b9005`

Full history: [CHANGELOG](https://github.com/tassadaru/Dinbox-Reborn/blob/main/CHANGELOG.md)

---

## v2.6.1-fix4

> A newer version is available: **[latest release](https://github.com/tassadaru/Dinbox-Reborn/releases/latest)**. This page is kept so every version stays downloadable.

**Dinbox Reborn 2.6.1-fix4: Frame-rate matching on live channels** · versionCode 2060104 · 1 Dec 2026 · status: superseded

## Downloader code: **7785890**

On a Fire TV / Fire Stick or Google TV / Android TV: open the **Downloader** app, type **7785890** and press **Go**, then **Install**.

### New in fix4
* fix3 asked VLC for the frame rate once, too early, so the TV stayed at 60 Hz on live channels. fix4 asks again for about 12 s and, if the stream states none, **measures** the frame rate (about 3 s) and snaps it to 23.976 / 25 / 29.97 / 50 / 59.94.
* Detailed log: `adb logcat -s DinboxFix`.

### Also included (everything from the earlier versions)
* fix3: **VLC player and frame-rate matching:** the TV follows the channel (25/50 fps -> 50 Hz, NTSC -> 59.94 Hz, film -> 24 Hz); no more 23.976 Hz on PAL channels.
* fix2: **Auto-reconnect:** after a network hiccup the picture comes back by itself instead of staying black; thread-leak fix while buffering.
* fix1: **Memory-leak fix:** ExoPlayer instead of Android's built-in player, which made Fire OS's `mediaserver` grow ~9 MB/min until Dinbox was killed.

### Install
* **New to this?** Follow the [step-by-step guide for beginners](https://github.com/tassadaru/Dinbox-Reborn/blob/main/installer/README.md) (Fire TV, Google TV / Android TV / Nvidia Shield, or a Windows PC).
* On the TV, in the **Downloader** app, type the code **7785890** and press **Go**. Or type the full address:
  ```
  https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix4/Dinbox-2.6.1-fix4.apk
  ```
* Installs on top of any older Dinbox Reborn and keeps the login. Coming from the official Dinbox: uninstall it first (you log in again). Going back to an older version: uninstall first.
* Turn on your TV's *Match frame rate* and *Surround sound* settings: see the [settings table](https://github.com/tassadaru/Dinbox-Reborn#settings-on-your-tv-for-the-best-picture-and-sound).

SHA-256 of `Dinbox-2.6.1-fix4.apk`: `155902846cb2393db73e72f43a27cbaaa24adcd823e8bc95b409ebfa99cf3a88`

Full history: [CHANGELOG](https://github.com/tassadaru/Dinbox-Reborn/blob/main/CHANGELOG.md)

---

## v2.6.1-fix3

> A newer version is available: **[latest release](https://github.com/tassadaru/Dinbox-Reborn/releases/latest)**. This page is kept so every version stays downloadable.

**Dinbox Reborn 2.6.1-fix3: VLC player and frame-rate matching** · versionCode 2060103 · 1 Dec 2026 · status: superseded by fix4 (the TV stayed at 60 Hz)

## Downloader code: **6545975**

On a Fire TV / Fire Stick or Google TV / Android TV: open the **Downloader** app, type **6545975** and press **Go**, then **Install**.

### New in fix3
* **VLC is the default player** (Dinbox's built-in libVLC 3.0.15 with hardware decoding; VLC's own decoders as backup).
* **Frame-rate matching:** 25/50 fps (PAL, SECAM) -> 50 Hz, 29.97/59.94 fps (NTSC) -> 59.94 Hz, 23.976/24 fps -> 24 Hz.
* No more 23.976 Hz on PAL channels (that came from ExoPlayer's hint in fix1/fix2).
* Known problem: on live channels the switch didn't happen (fixed in fix4).

### Also included (everything from the earlier versions)
* fix2: **Auto-reconnect:** after a network hiccup the picture comes back by itself instead of staying black; thread-leak fix while buffering.
* fix1: **Memory-leak fix:** ExoPlayer instead of Android's built-in player, which made Fire OS's `mediaserver` grow ~9 MB/min until Dinbox was killed.

### Install
* **New to this?** Follow the [step-by-step guide for beginners](https://github.com/tassadaru/Dinbox-Reborn/blob/main/installer/README.md) (Fire TV, Google TV / Android TV / Nvidia Shield, or a Windows PC).
* On the TV, in the **Downloader** app, type the code **6545975** and press **Go**. Or type the full address:
  ```
  https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix3/Dinbox-2.6.1-fix3.apk
  ```
* Installs on top of any older Dinbox Reborn and keeps the login. Coming from the official Dinbox: uninstall it first (you log in again). Going back to an older version: uninstall first.
* Turn on your TV's *Match frame rate* and *Surround sound* settings: see the [settings table](https://github.com/tassadaru/Dinbox-Reborn#settings-on-your-tv-for-the-best-picture-and-sound).

SHA-256 of `Dinbox-2.6.1-fix3.apk`: `54ccbbbf68b2160cd4dab10124e0b1d570825ef5f8ce62d38ca1f4a1847a5958`

Full history: [CHANGELOG](https://github.com/tassadaru/Dinbox-Reborn/blob/main/CHANGELOG.md)

---

## v2.6.1-fix2

> A newer version is available: **[latest release](https://github.com/tassadaru/Dinbox-Reborn/releases/latest)**. This page is kept so every version stays downloadable.

**Dinbox Reborn 2.6.1-fix2: Auto-reconnect** · versionCode 2060102 · 30 Nov 2026 · status: long-tested fallback

## Downloader code: **4700553**

On a Fire TV / Fire Stick or Google TV / Android TV: open the **Downloader** app, type **4700553** and press **Go**, then **Install**.

### New in fix2
* **Auto-reconnect:** when a stream fails (network drop, stalled server, "behind live window"), the app reconnects to the same channel by itself: up to 8 tries in 5 minutes (2, 4, 8, 16, 30 s apart). Before, the picture stayed black until you changed channel.
* HTTP errors (e.g. 402 when a stream link expires) still go to the Dinbox portal, which fetches a fresh link in about 9 seconds.
* Fixed a timer-thread leak during buffering.

### Also included (everything from the earlier versions)
* fix1: **Memory-leak fix:** ExoPlayer instead of Android's built-in player, which made Fire OS's `mediaserver` grow ~9 MB/min until Dinbox was killed.

### Install
* **New to this?** Follow the [step-by-step guide for beginners](https://github.com/tassadaru/Dinbox-Reborn/blob/main/installer/README.md) (Fire TV, Google TV / Android TV / Nvidia Shield, or a Windows PC).
* On the TV, in the **Downloader** app, type the code **4700553** and press **Go**. Or type the full address:
  ```
  https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix2/Dinbox-2.6.1-fix2.apk
  ```
* Installs on top of any older Dinbox Reborn and keeps the login. Coming from the official Dinbox: uninstall it first (you log in again). Going back to an older version: uninstall first.
* Turn on your TV's *Match frame rate* and *Surround sound* settings: see the [settings table](https://github.com/tassadaru/Dinbox-Reborn#settings-on-your-tv-for-the-best-picture-and-sound).

SHA-256 of `Dinbox-2.6.1-fix2.apk`: `91617b2cae0b304fc2d6230dd5d09b78fcbebbab1c9349427c60d78a1e94fab7`

Full history: [CHANGELOG](https://github.com/tassadaru/Dinbox-Reborn/blob/main/CHANGELOG.md)

---

## fix1 (not published as a release)

* ExoPlayer is the default player, instead of Android's built-in player that made Fire OS's `mediaserver` grow ~9 MB a minute until Dinbox was killed. Measured over 2 hours on 3 devices: no leak.
