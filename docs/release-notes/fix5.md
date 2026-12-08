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
