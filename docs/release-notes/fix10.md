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
