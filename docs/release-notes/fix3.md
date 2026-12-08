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
