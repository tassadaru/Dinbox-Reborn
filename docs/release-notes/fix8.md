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
