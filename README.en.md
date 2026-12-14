[Română](README.md) · **English**

# Dinbox Reborn: Dinbox for Fire TV, Fire Stick and Android TV

An unofficial patched build of the **Dinbox** IPTV app (`tv.dinboxtv.stb` 2.6.1) that fixes
playback problems: memory leak, black screens, wrong refresh rate (23.976/60 Hz instead of 50 Hz)
and stereo-only sound.

## New to this? Start here

**You don't need a PC or any technical knowledge.** On the TV:

1. Install the free **Downloader** app (Fire TV: search for it; Google TV / Android TV: Google Play).
2. Allow Downloader to install apps (*Install unknown apps*).
3. If the **official** Dinbox is installed, uninstall it (you will log in again afterwards).
4. In Downloader, type the code **4686929** and press **Go**, then **Install**.
   The code opens this download link (you can also type it in full):
   ```
   https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix12/Dinbox-2.6.1-fix12.apk
   ```
5. Open Dinbox and log in.

Every click, spelled out for **Fire TV**, **Google TV / Android TV / Nvidia Shield** and the
**Windows PC installer**, is in the
**[step-by-step install guide for beginners](installer/README.en.md)**.

Already have Dinbox Reborn? Just install the new version the same way: it goes on top and you
**stay logged in**.

## Download

| Version | Downloader code | Download (click to save the APK) | What's in it |
|---|---|---|---|
| **2.6.1-fix12: latest** | **4686929** | [**⬇ Dinbox-2.6.1-fix12.apk**](https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix12/Dinbox-2.6.1-fix12.apk) | New ExoPlayer (Media3 1.11.1) on Android 8+; new VLC (3.0.25); exact frame rate, no stutter; when the stream stops, the picture stays on screen instead of going black, with a clear message in the middle (Romanian and English) that also shows the retries; asks the provider for a fresh link at once and retries every 3 seconds for up to a minute; plus everything from fix11 |
| 2.6.1-fix11: stable | **9482754** | [⬇ Dinbox-2.6.1-fix11.apk](https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix11/Dinbox-2.6.1-fix11.apk) | Favourites kept on the TV (the TV decides, your provider account follows) and follow channels when the provider changes its list; hold OK to add/remove on any list; your own order (list, name, date, custom); instant lists; favourites backup from a PC; empty-stream countdown; version on the start screen; automatic update from GitHub; plus everything from fix10 |
| 2.6.1-fix10 | **2480019** | [⬇ Dinbox-2.6.1-fix10.apk](https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix10/Dinbox-2.6.1-fix10.apk) | Aspect ratio that works with both players (Fit, Zoom, Fill, 16:9, 4:3), Fit by default and remembered; no access to media files; plus everything from fix9: all audio tracks in the menu, VLC for channels ExoPlayer can't play, best audio track, frame-rate matching, Dolby passthrough |
| 2.6.1-fix9 | **8127283** | [⬇ Dinbox-2.6.1-fix9.apk](https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix9/Dinbox-2.6.1-fix9.apk) | Aspect-ratio options don't work properly (fixed in fix10) |
| 2.6.1-fix8 | **7533711** | [⬇ Dinbox-2.6.1-fix8.apk](https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix8/Dinbox-2.6.1-fix8.apk) | Superseded: the switch to VLC never happened (no sound on Eurosport 4K), and HLS channels showed only one audio track |
| 2.6.1-fix7 | **4194790** | [⬇ Dinbox-2.6.1-fix7.apk](https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix7/Dinbox-2.6.1-fix7.apk) | VLC only; frame-rate switch and surround passthrough on Fire TV |
| 2.6.1-fix6 | **4293104** | [⬇ Dinbox-2.6.1-fix6.apk](https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix6/Dinbox-2.6.1-fix6.apk) | VLC; on Fire OS 8 the TV can stay at 60 Hz, and on Fire TV the sound is stereo only |
| 2.6.1-fix5 | **1307992** | [⬇ Dinbox-2.6.1-fix5.apk](https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix5/Dinbox-2.6.1-fix5.apk) | Same as fix6, but channels with a stereo and a 5.1 track play the stereo one |
| 2.6.1-fix4 | **7785890** | [⬇ Dinbox-2.6.1-fix4.apk](https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix4/Dinbox-2.6.1-fix4.apk) | VLC without passthrough (surround is decoded, often to stereo on soundbars) |
| 2.6.1-fix3 | **6545975** | [⬇ Dinbox-2.6.1-fix3.apk](https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix3/Dinbox-2.6.1-fix3.apk) | Superseded: the frame-rate switch did not work on live channels (the TV stayed at 60 Hz) |
| 2.6.1-fix2: fallback | **4700553** | [⬇ Dinbox-2.6.1-fix2.apk](https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix2/Dinbox-2.6.1-fix2.apk) | ExoPlayer, auto-reconnect, memory-leak fix; no frame-rate matching, no passthrough |

**Which one should I install?** The latest (**fix12**). If it
gives you trouble, uninstall it and install **fix11**, the previous stable version, or **fix2**, the
long-tested fallback (you will log in again, because Android doesn't allow going back to a lower
version without uninstalling). Before that, you can save your favourites with
`installer\Backup-Favourites.bat` (see [Favourites](#favourites)).

* Every version stays available here and on the
  [Releases page](https://github.com/tassadaru/Dinbox-Reborn/releases). SHA-256 checksums are in
  [`releases/SHA256SUMS`](releases/SHA256SUMS).
* What changed in each version: [Version history](#version-history) below, and the more
  technical [CHANGELOG](CHANGELOG.md).

## Settings on your TV for the best picture and sound

The app can only ask; your device's own settings decide.

| | Fire TV | Google TV / Android TV / Nvidia Shield |
|---|---|---|
| **Refresh rate follows the channel** (50 Hz for European channels) | *Settings > Display & Sounds > Display > Match Original Frame Rate*: **On** | *Settings > Display & Sound > Advanced display settings > Match content frame rate*: **Seamless only** or **Always** (Shield: *Match content frame rate*) |
| **Surround sound / Dolby** to a soundbar or receiver | *Settings > Display & Sounds > Audio > Surround Sound*: **Best Available** | *Settings > Display & Sound > Advanced sound settings > Surround sound*: **Auto** |

The exact menu names vary a little between models. *Stereo* / *Never* for surround means stereo.

## What it fixes (all versions together)

| Problem in the original Dinbox 2.6.1 | Fixed in |
|---|---|
| **Memory leak:** live TV makes Fire OS's `mediaserver` grow ~9 MB/min until Dinbox is killed | fix1 |
| **Black screen** after a network hiccup until you change channel | fix2 (auto-reconnect) |
| Thread leak while buffering | fix2 |
| **Wrong refresh rate:** 23.976 Hz on PAL channels | fix3 |
| TV stayed at **60 Hz** on live channels | fix4, and on Fire OS 8: fix7 |
| **Dolby / DTS** arrived as stereo PCM | fix5, effective on Fire TV from fix7 |
| Stereo track played although a **5.1 track** exists | fix6 (VLC), fix8 (by what your speakers can play) |
| Codecs or streams one player can't handle | fix8 (ExoPlayer first, VLC as automatic fallback), working from fix9 |
| **No sound** on channels with MP2 audio (e.g. Eurosport 4K) | fix9 |
| Only one audio track in the **sound menu** on HLS channels | fix9 |
| **Aspect ratio** options doing nothing, stacking, or forgotten at every channel; no 4:3 | fix10 |
| App asks for access to **photos and media** | fix10 (access removed) |
| **Favourites** are sent to the provider and get lost or mixed up when it changes its list | fix11 (kept on the TV) |
| Can't add a channel to favourites from the list with a Fire TV remote (no blue button) | fix11 (hold OK) |
| Favourites can't be reordered with remotes that have no Menu/⏪⏩ (Xiaomi Mi Box, Google TV Streamer) | fix11 (hold OK in Favorites: Play / Move / Remove) |
| Favourites can't be reordered | fix11 |
| Endless *Connection error* when the provider sends an empty stream | fix11 (retry every 10 s, 6 times) |
| Every new version had to be installed by hand; the provider's portal could offer the official Dinbox | fix11 (automatic update from GitHub) |
| **Black screen** for a few seconds (or longer) when the provider interrupts the stream or the connection drops | fix12 (the picture stays, with a message; a fresh link at once, then every 3 s for up to a minute) |

## Version history

Newest first. Each version contains everything from the versions below it.

<a name="fix12"></a>
### fix12 (latest): new ExoPlayer (Media3), the picture stays on screen when the stream stops

* **New player: the current ExoPlayer (Media3 1.11.1)** instead of the 2021 ExoPlayer 2.14.1, on
  Android 8 and newer (Fire OS 7/8, Android TV boxes). Five years of improvements to live HLS, decoding,
  sound and error recovery. Every earlier fix stays: all audio tracks, the best sound for your speakers,
  aspect ratio, frame rate, the empty-stream countdown, and the switch to VLC for channels ExoPlayer
  can't play. Older devices (or if Media3 doesn't start) keep the old ExoPlayer.
* **New VLC: libVLC 3.7.8 (VLC 3.0.25)**, VideoLAN's official package, instead of VLC 3.0.15. Ten releases
  of fixes for decoding, sound and live streams. VLC stays the fallback for channels ExoPlayer can't play.
  The app now carries only the ARM versions (every Fire TV and Android TV box), so it is smaller:
  53 MB instead of 85 MB.

* **No more black screen.** When a channel that was playing stops (the provider briefly interrupts
  the broadcast, the connection drops, or the picture is stuck for more than 6 seconds), the last
  picture stays on screen.
* **A clear message in the middle of the screen** says in plain words, in Romanian and English, what
  happened, and shows the retries, for example: *The picture paused. The TV provider briefly
  interrupted the broadcast. Reconnecting… attempt 3 of 20 · next in 2 s*. If the picture is only
  late (between 2 and 6 seconds), the message says it is waiting for the signal.
* **Faster reconnect.** Dinbox asks the provider for a fresh link for the channel at once (before,
  the portal waited about 5–15 seconds), then every 3 seconds, for up to a minute. When it works,
  the message says *The broadcast is back*. If it still doesn't work after a minute, the message
  suggests another channel and the provider's portal takes over, as before.
* Changing the channel or leaving the player stops the retries.
* The messages for a channel that sends an empty stream (from fix11) are now in English too.
* **No more stutter on Fire TV, Nvidia Shield, Xiaomi Mi Box S, Google TV Streamer and other Android TV
  boxes:** Dinbox switches the TV to the channel's exact rate and now tells 23.976 from 24, 29.97 from 30
  and 59.94 from 60 frames per second (measured from the frames' timestamps). If the TV has no exact
  match, it is left as it is (a near miss would stutter).

<a name="favourites"></a>
### fix11: favourites on the TV, hold OK, your own order

* **Favourites are kept on the TV.** At the first start, the favourites you already have with the
  provider are copied once. They are stored in the app's private storage (a few KB each, with a small logo or poster),
  with no media permission.
* **The TV decides, the provider follows.** After that one-time copy, your favourites (channels and
  films) live on the TV. Whatever you add or remove is sent to your provider account at once, and if
  the provider's list differs (changed on another device, in the official app, or reset by the
  provider), it is overwritten from the TV at the next start. The provider never changes the TV's
  favourites. Your order, the name/logo history and the greyed *unavailable* entries stay on the TV.
* **Favourites survive provider changes.** Each one remembers its last 3 names and logos/posters,
  so it follows a channel that is renumbered, renamed, given a new logo or re-added. An SD channel
  that disappears moves to its HD version. One that can't be found is kept for 90 days, greyed out
  and marked *unavailable*, at the end of Favorites (and at the end of the full channel list); it
  can't be played and you can remove it as usual.
* **Buttons:**

  | Where | Button | What it does |
  |---|---|---|
  | Any channel or film list | **OK** | Plays (always) |
  | Any channel or film list | **Hold OK** (about half a second) | A menu: **Play**, **Add to favourites** or **Remove from favourites** (whichever applies) |
  | Favorites (channels) | **Hold OK** | A menu: **Play**, **Move…** (Up or Down then keep moving with the arrows, To the top, To the bottom, Free move with the arrows and OK = done, Sort: list / name / date / custom; works whether Favorites is a list or a grid of tiles), **Remove**. Works with any remote (Xiaomi Mi Box, Google TV Streamer, ...) |
  | Favorites (channels) | **Menu ☰** (Fire TV remote) | Switches the order: *as in the channel list*, *by name*, *by date added*, *custom* |
  | Favorites (channels) | **⏪ / ⏩** (Fire TV remote) | Moves the highlighted channel up / down (switches to the custom order) |

  Lists update at once and the cursor stays where it is. The first 3 times you open Favorites, a
  tip reminds you of the buttons (it closes at the first button press). The order is kept after
  restarts. The provider's **edit list** screen also saves favourites on the TV.
* **Favourites backup from a Windows PC** (favourites only, no login):
  `installer\Backup-Favourites.bat` saves them in `favourites-backup\<date-time>`, and
  `installer\Restore-Favourites.bat` puts them back. They use adb, like the installer (see the
  [guide](installer/README.en.md#way-c-with-a-windows-pc-install-dinboxbat), steps C2–C4).
* **Channel that sends an empty stream:** instead of an endless *Connection error*, a countdown in
  the middle of the screen retries every 10 seconds, 6 times, then says the channel isn't
  available right now. Changing channel stops it.
* **Version and build number** shown under the user ID on the start screen (for example
  *Dinbox Reborn 2.6.1-fix11 (2060122)*).
* **At start, in this order:** 1. checks GitHub for a newer version; 2. loads the provider's channel
  list and checks what changed since the last start (new, gone, renamed channels, broken entries);
  3. refreshes the favourites (follows the ones that moved or were renamed). If your favourites were
  affected, a short message says how many were followed or are unavailable.
* **Automatic update from GitHub.** Right at start (and every 12 hours while it stays open), Dinbox
  Reborn checks GitHub for a newer version. If there is one, the start
  screen shows *Update available* under the version, and a window with three buttons: **Update**,
  **Later** (asks again at the next start) and **Skip** (never asks again for that version).
  * On **Update** the APK is downloaded straight from GitHub (the percentage shows in the middle of
    the screen), checked (its SHA-256 must match the published release), then Fire TV shows its own
    install screen: press **Install**. The login, settings and favourites stay.
  * **Once**, Fire TV must allow Dinbox to install apps:
    *Settings > My Fire TV > Developer Options > Install unknown apps > Dinbox*: **On**. If it isn't
    allowed, the window tells you where and has a button that opens the settings. Fire TV closes
    Dinbox when you turn it on; open Dinbox again and the update carries on by itself (without
    downloading again if the file was already downloaded).
  * Only one plain request goes to GitHub (nothing about the device or you). The update offered by
    the provider's portal (which would bring back the official Dinbox) is switched off.
  * Don't want updates? Press **Skip**; you can always install by hand, as before.
* Tested on a Fire TV Stick 4K (Fire OS 8); the hold-OK menus and moving favourites also on a Xiaomi Mi Box S and a Google TV Streamer. Please report anything odd.

### fix10: aspect ratio that works, Fit by default, no media access

* **The same five aspect options with both players, live and VOD:**

  | Option | Effect |
  |---|---|
  | Fit (default) | Whole picture, original shape, black bars where needed |
  | Zoom | Fills the screen without distortion, cropping the edges; if the picture already fills the screen, zooms in by 4/3 (removes the side bars of 4:3 shows inside a 16:9 frame) |
  | Fill | Stretches to the screen |
  | 16:9 | Picture forced to 16:9 |
  | 4:3 | Picture forced to 4:3, bars left and right |

* **What was wrong:** each player had its own list with different names (an unknown name became
  "stretch", and ExoPlayer had no 4:3 or 16:9); the choice was forgotten at every channel change or
  VOD; on VLC the options did nothing, because Dinbox registered VLC's picture-size callback and
  then ignored it; VLC's zoom stayed when another option was picked, so options stacked; and VLC
  forced 16:9 on every new picture, stretching 4:3 programmes.
* **Now** the app sizes the picture itself from the video's real shape and the option chosen,
  every option replaces the previous one, and the choice is kept across channels, VODs, the switch
  to VLC and restarts. **Fit is the default** (Dinbox used to stretch), also in the small preview
  window. Tested on a Fire TV Stick 4K: live through ExoPlayer and VLC, and a 2.40:1 film (Fit
  1920×800, Zoom 2592×1080, 4:3 1440×1080).
* **No access to photos and media.** The app no longer asks for it, and updating removes it where it
  was allowed. Dinbox only used it for a device-ID file on the TV's storage; without it, Dinbox uses
  the ID it keeps inside the app, as on every device that answered Deny. A device that answered
  Allow before may get a different device ID and may have to log in again.

### fix9: every audio track in the menu, and sound on Eurosport 4K

* **The sound menu has all audio tracks again.** On HLS channels (links ending in `.m3u8`), this
  ExoPlayer version kept only one audio track per format, so a channel with, say, Romanian and
  English AAC showed one track and the menu had nothing to choose. fix9 makes ExoPlayer keep every
  audio track. The automatic choice (most channels your speakers can play) still happens, and you
  can always pick another track in the menu.
* **Sound on Eurosport 4K and other channels ExoPlayer can't play.** Eurosport 4K sends its audio
  as MPEG Layer II (MP2), which ExoPlayer can't decode on Fire TV: the picture played without
  sound. fix8 was meant to switch such channels to VLC, but its trigger listened on a code path
  Dinbox only uses for the old built-in player, so the switch never happened. fix9 hooks the path
  ExoPlayer and VLC really use. Tested on a Fire TV Stick 4K: Eurosport 4K switches to VLC, plays
  the English MP2 track (Romanian selectable), and the TV runs at 4K 50 Hz.
* The log (`adb logcat -s DinboxFix`) now lists every track ExoPlayer finds, each player state and
  every ExoPlayer error.
* Later found: the aspect-ratio options didn't work properly with either player (fixed in fix10).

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
* Later found: the automatic switch to VLC didn't trigger, and HLS channels showed only one audio
  track. Both fixed in fix9.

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
  Digital / DD+ passthrough and multichannel PCM. If you notice the sound out of sync with the
  picture, please report it; that is likely why VLC had that rule for old Fire TVs.

### fix6: play the 5.1 track automatically (VLC)

Many channels (e.g. ProTV, HBO) carry a **stereo track first and a 5.1 track second**. Like most
players, VLC starts with the first one, so the soundbar stayed on *PCM* / stereo.

* fix6 looks at the channel's audio tracks a few seconds after it starts. If another track **in
  the same language** has more channels, it switches to that one. At equal channels it prefers
  Dolby Digital Plus, then Dolby Digital, then DTS. It never changes the language.
* Every track and the formats your TV or soundbar accepts are logged: `adb logcat -s DinboxFix`.
* Limit: **AAC 5.1 cannot be passed through.** Only Dolby and DTS can. AAC 5.1 is decoded to
  multichannel audio, which reaches a soundbar as 5.1 over HDMI or eARC, but only as stereo over
  plain ARC.
* Later found: VLC 3.0.15 can't play some extra audio tracks it lists (e.g. on HBO 3 and ProTV);
  that's why fix8 puts ExoPlayer first.

### fix5: surround sound passthrough (VLC)

Dinbox's VLC player can send Dolby and DTS audio untouched over HDMI, but Dinbox never switched
this on. fix5 switches passthrough on:

* **Dolby Digital (AC-3), Dolby Digital Plus (E-AC-3, including Atmos), DTS, DTS-HD and Dolby
  TrueHD** go untouched to the TV, soundbar or AV receiver, which decodes them (HDMI, ARC, eARC).
* Formats your device doesn't accept are decoded by VLC to up to 8 channels.
* Your device's own surround setting decides (see the settings table above).
* Limits: most Fire TVs don't pass DTS through; with passthrough the volume is controlled by the
  TV, soundbar or receiver; Dolby AC-4 is not supported by this VLC version.
* On Fire TV this only took effect from fix7 (see above).

### fix4: frame-rate matching that works on live channels

fix3 left the TV at 60 Hz on live channels. libVLC only learns a live TS/HLS stream's frame rate
after decoding starts, but fix3 asked once, too early, and libVLC's Java side then cached the
empty answer. fix4 asks again over the first seconds, clearing that cache each time. If the stream
still states no frame rate, fix4 **measures** it from the decoded frames (about 3 s) and snaps it
to 23.976 / 25 / 29.97 / 50 / 59.94. Every step is logged: `adb logcat -s DinboxFix`.

### fix3: VLC player and frame-rate matching (superseded by fix4)

* **VLC became the default player.** Dinbox already ships libVLC 3.0.15 (with FFmpeg, dav1d AV1,
  AC-3/E-AC-3, DTS, ...) but leaves it switched off. fix3 turned it on, with hardware decoding and
  VLC's software decoders as a fallback.
* **The TV follows the stream's real frame rate:**

  | Stream | TV refresh rate |
  |---|---|
  | 25 or 50 fps (PAL and SECAM) | 50 Hz |
  | 29.97 or 59.94 fps (NTSC) | 59.94 Hz |
  | 23.976 or 24 fps (film) | 24 Hz |

* Fixed the switch to **23.976 Hz on PAL channels**, which came from the ExoPlayer of fix1/fix2.
* Known limits: HDR (HLG) passthrough depends on the device; 4K AV1 on devices without AV1
  hardware (e.g. Nvidia Shield) is decoded in software and is too slow; Dolby AC-4 is not
  supported.

### fix2: auto-reconnect

* **Stream stops on a black screen** was fixed. When a stream fails (network drop, stalled server,
  "behind live window"), the original app never retries and the picture stays black until you
  change channel. fix2 reconnects to the same channel by itself, exactly like a channel change. It
  waits 2, 4, 8, 16, 30, 30, 30 and 30 s between tries (up to 8 tries in 5 min), then shows the
  error as before. Changing channel or stopping playback cancels it.
* HTTP status errors (for example **402** when a stream link expires) are deliberately **not**
  retried. The Dinbox portal already handles them by fetching a fresh link, and the picture comes
  back in about 9 seconds.
* **Thread leak:** every buffering spell started a new timer thread without stopping the previous
  one. The previous timer is now cancelled first.

### fix1: memory-leak fix (not published as a release)

Live TV played through Android's built-in player, which makes Fire OS's `mediaserver` grow by
~9 MB/min until Dinbox is killed. Dinbox's own ExoPlayer was made the default player, and existing
installs were switched to it on first start. Measured on 30 Nov 2026 over about 2 h of live TV on
3 devices (Fire OS 7 and 8): `mediaserver` stayed flat at 2–7 MB.

## Compatibility

* Android 4.2+ (minSdk 17, targetSdk 33). That covers **every Fire OS from 3 to 8**: all Fire TV
  Sticks (1st gen to 4K Max 2nd gen), Fire TV boxes and Cubes, and Fire TV smart TVs (Toshiba,
  Insignia, Omni, ...), plus Google TV, Android TV boxes and Nvidia Shield.
* 32- and 64-bit ARM, plus x86/x86_64, all in one APK.
* Signed with APK signature schemes v1 (SHA-1), v2 and v3.

## Install, update, uninstall

* **Install:** follow the **[beginner's install guide](installer/README.en.md)**: on the TV with
  Downloader (Fire TV or Google TV / Android TV), or from a Windows PC with
  [`installer/Install-Dinbox.bat`](installer/), which downloads everything it needs and does the
  rest over the network.
* **Update to a newer Dinbox Reborn:** install it the same way, on top. You stay logged in.
* **Go back to an older Dinbox Reborn:** uninstall first, then install the older one, and log in
  again (Android refuses to install a lower version on top).
* **Coming from the official Dinbox:** it must be uninstalled first, because this build is signed
  with a different key. You log in again; your account and subscription are not affected.
* Vendor updates will not install over this build. If the vendor ships a fixed version,
  uninstall this one and install theirs.

## Check that it works (optional, for people who use adb)

While a live channel is playing:

```
adb shell dumpsys media.player | grep -c connId   # 0 = no native MediaPlayer (no memory leak)
adb shell dumpsys meminfo mediaserver             # TOTAL stays a few MB
adb logcat -s DinboxFix                           # audio tracks, chosen track, frame rate, reconnects, VLC fallback
```

## Build it yourself

```
KS_PASS=yourpass scripts/build.sh Dinbox-2.6.1-original.apk your.jks youralias
```

The script decodes the original APK, applies [`patch/`](patch/), sets the version, rebuilds and
signs it. See [docs/BUILD.md](docs/BUILD.md) and, for every change in detail,
[docs/TECHNICAL.md](docs/TECHNICAL.md).

The original APK and any signing keys are **not** included in this repository.

## Disclaimer

Dinbox is the property of its vendor. This is an unofficial patch for personal use. It is not
affiliated with or endorsed by the vendor, and you use it at your own risk. The patched APK
contains no account data: everyone logs in with their own account.
