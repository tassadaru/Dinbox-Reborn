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
