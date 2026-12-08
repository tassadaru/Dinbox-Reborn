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
