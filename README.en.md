[Română](README.md) · **English**

# Dinbox Reborn: Dinbox for Fire TV, Fire Stick and Android TV

**Dinbox Reborn** is the **Dinbox** IPTV app (`tv.dinboxtv.stb` 2.6.1), fixed: an unofficial build
that replaces the official one and uses the same account. No more black screens, smooth motion (the
TV switches to the right rate by itself, for example 50 Hz), surround sound reaches your soundbar,
your favourites stay on the TV, and the app updates itself.

<a name="start-here"></a>
## New to this? Start here

**All you need is the remote.** No PC, no technical knowledge.

1. Install the free **Downloader** app (on Fire TV, search for it; on Google TV / Android TV, it's in
   Google Play).
2. Allow Downloader to install apps (the *Install unknown apps* setting).
3. Is the **official** Dinbox on the TV? Uninstall it. You'll log in again afterwards; your account
   and subscription don't change.
4. Open Downloader, type the code **4686929**, press **Go**, then **Install**.
   The code opens this link (you can type it in full if you prefer):
   ```
   https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix12/Dinbox-2.6.1-fix12.apk
   ```
5. Open Dinbox and log in. Done.

Every step, with every button to press, for **Fire TV**, for **Google TV / Android TV / Nvidia
Shield** and for **a Windows PC**, is in the
**[step-by-step guide for beginners](installer/README.en.md)**.

**Already have Dinbox Reborn?** Nothing to do: the app offers the new version by itself when it
starts. You can also install it by hand as above; it goes on top of the old one and **you stay
logged in**.

<a name="download"></a>
## Download

On the TV, the **Downloader code** is easiest. On a computer, click the link to save the APK file.

| Version | Downloader code | Download | In short |
|---|---|---|---|
| **2.6.1-fix12: latest** | **4686929** | [**⬇ Dinbox-2.6.1-fix12.apk**](https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix12/Dinbox-2.6.1-fix12.apk) | New players (ExoPlayer Media3 1.11.1 and VLC 3.0.25); no stutter (the exact rate, e.g. 23.976 is not 24); films play; when the stream stops, the picture stays with a clear message and Dinbox asks for a fresh link at once; plus everything in fix11 |
| 2.6.1-fix11: previous version | **9482754** | [⬇ Dinbox-2.6.1-fix11.apk](https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix11/Dinbox-2.6.1-fix11.apk) | Favourites stay on the TV; hold OK to add or remove; your own order; countdown on an empty stream; version on the start screen; automatic updates from GitHub; plus everything in fix10 |
| 2.6.1-fix10 | **2480019** | [⬇ Dinbox-2.6.1-fix10.apk](https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix10/Dinbox-2.6.1-fix10.apk) | Aspect ratio works (Fit, Zoom, Fill, 16:9, 4:3), Fit by default; no media access; plus everything in fix9 |
| 2.6.1-fix9 | **8127283** | [⬇ Dinbox-2.6.1-fix9.apk](https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix9/Dinbox-2.6.1-fix9.apk) | Every audio track in the menu, sound on Eurosport 4K; aspect ratio broken (fixed in fix10) |
| 2.6.1-fix8 | **7533711** | [⬇ Dinbox-2.6.1-fix8.apk](https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix8/Dinbox-2.6.1-fix8.apk) | Superseded: the switch to VLC never happened, HLS channels showed one audio track |
| 2.6.1-fix7 | **4194790** | [⬇ Dinbox-2.6.1-fix7.apk](https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix7/Dinbox-2.6.1-fix7.apk) | VLC only; refresh-rate switching and surround sound work on Fire TV |
| 2.6.1-fix6 | **4293104** | [⬇ Dinbox-2.6.1-fix6.apk](https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix6/Dinbox-2.6.1-fix6.apk) | Superseded: on Fire OS 8 the TV may stay at 60 Hz and sound is stereo only |
| 2.6.1-fix5 | **1307992** | [⬇ Dinbox-2.6.1-fix5.apk](https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix5/Dinbox-2.6.1-fix5.apk) | Superseded: like fix6, but plays the stereo track even when there's a 5.1 one |
| 2.6.1-fix4 | **7785890** | [⬇ Dinbox-2.6.1-fix4.apk](https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix4/Dinbox-2.6.1-fix4.apk) | Superseded: VLC without passthrough (surround decoded, often stereo on a soundbar) |
| 2.6.1-fix3 | **6545975** | [⬇ Dinbox-2.6.1-fix3.apk](https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix3/Dinbox-2.6.1-fix3.apk) | Superseded: on live channels the TV stayed at 60 Hz |
| 2.6.1-fix2: fallback | **4700553** | [⬇ Dinbox-2.6.1-fix2.apk](https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix2/Dinbox-2.6.1-fix2.apk) | The basic fixes only: auto-reconnect, no memory leak |

**Which one should I install?** The latest, **fix12**. If it gives you trouble, go back to
**fix11** (the previous version) or **fix2** (the longest-tested fallback). To install an **older**
version, Android makes you uninstall Dinbox first and log in again. You can save your favourites
from a PC first (see [Favourites](#favourites)).

* Every version stays available, here and on the
  [Releases page](https://github.com/tassadaru/Dinbox-Reborn/releases). SHA-256 checksums are in
  [`releases/SHA256SUMS`](releases/SHA256SUMS).
* What each version brings: [Version history](#version-history) below, and in detail in the
  [CHANGELOG](CHANGELOG.md).

<a name="settings"></a>
## Settings on your TV for the best picture and sound

**Refresh rate:** nothing to set. Dinbox measures how many frames per second the channel has and
switches the TV to the exact rate by itself (for example 50 Hz for European channels at 25 or 50
frames per second). On Nvidia Shield, Xiaomi Mi Box, Google TV Streamer and other Android TV boxes
it does the same for films (23.976 or 24 frames per second).

**Surround sound** depends on a device setting that Dinbox can't change:

| | Fire TV | Google TV / Android TV / Nvidia Shield |
|---|---|---|
| **Surround / Dolby sound** to a soundbar or receiver | *Settings > Display & Sounds > Audio > Surround Sound*: **Best Available** | *Settings > Display & Sound > Advanced sound settings > Surround sound*: **Auto** |
| *Optional, only for films on Fire TV:* 23.976 / 24 Hz | *Settings > Display & Sounds > Display > Match Original Frame Rate*: **On** (and *Video Resolution*: **Auto**) | not needed |

Why the optional row: on Fire TV, the system only lets apps use the film rates (23.976, 24,
29.97 Hz) while *Match Original Frame Rate* is on. Without it, Dinbox still switches by itself for
TV channels (50 Hz), and films play at 59.94 Hz.

Menu names differ a little from one model to another. Only TV speakers or headphones? Leave the
sound setting as it is: Dinbox then plays stereo.

## What it fixes (all versions together)

| Problem in the original Dinbox 2.6.1 | Fixed in |
|---|---|
| **Memory leak:** after a while of live TV, the Fire TV slows down until Dinbox is force-closed | fix1 |
| **Black screen** after a network drop, until you change the channel | fix2 |
| Timers left running at every buffering | fix2 |
| The TV switched to **23.976 Hz** on European channels | fix3 |
| The TV stayed at **60 Hz** on live channels | fix4; on Fire OS 8 from fix7 |
| **Dolby / DTS** reached the soundbar as stereo | fix5; on Fire TV from fix7 |
| The stereo track played although there was a **5.1 track** | fix6, fix8 |
| Channels one player can't play | fix8 (automatic switch to the other player), working from fix9 |
| **No sound** on channels with MP2 audio (e.g. Eurosport 4K) | fix9 |
| Only one track in the **audio menu** on HLS channels | fix9 |
| **Aspect ratio** options do nothing or pile up; no 4:3 | fix10 |
| The app asks for access to **photos and media files** | fix10 (access removed) |
| **Favourites** get lost or mixed up when the provider changes its list | fix11 |
| No way to add a favourite from a list with the Fire TV remote | fix11 (hold OK) |
| Favourites can't be sorted or moved with every remote | fix11 |
| Endless *Connection error* when the provider sends an empty stream | fix11 |
| Every new version has to be installed by hand | fix11 (automatic updates) |
| **Black screen** when the provider interrupts the broadcast for a moment | fix12 (the picture stays, with a message; fresh link at once) |
| **Stutter** on Nvidia Shield, Xiaomi Mi Box S, Google TV Streamer (23.976 treated as 24, 29.97 as 30) | fix12 |
| Old players (2021 ExoPlayer, VLC 3.0.15) | fix12 (ExoPlayer Media3 1.11.1, VLC 3.0.25) |

<a name="version-history"></a>
## Version history

Newest first. Each version contains everything in the ones below it.

<a name="fix12"></a>
### fix12 (latest): new players, no stutter, the picture stays on screen

* **No stutter.** Dinbox measures the real rate of every channel or film from the frames' timestamps
  and switches the TV to the **exact** rate: it tells 23.976 from 24, 29.97 from 30 and 59.94 from
  60 frames per second. That fixes the stutter on Nvidia Shield, Xiaomi Mi Box S, Google TV Streamer
  and other Android TV boxes. If the TV doesn't have exactly that rate, it stays as it was (a nearly
  matching rate would stutter too).
* **New ExoPlayer (Media3 1.11.1)** on Android 8 and newer (Fire OS 7 and 8, Android TV boxes),
  instead of the 2021 ExoPlayer: five years of improvements to live streams, decoding, sound and
  error recovery. Older devices keep the old ExoPlayer.
* **New VLC (3.0.25)**, VideoLAN's official package, instead of VLC 3.0.15. VLC stays the fallback
  for channels ExoPlayer can't play.
* **No more black screen.** When a channel that was playing stops (the provider interrupts the
  broadcast, the connection drops, or the picture is stuck for more than 6 seconds), the last
  picture stays on screen.
* **A clear message in the middle of the screen**, in Romanian and English, says what happened and
  shows the retries, for example: *The picture paused. The TV provider briefly interrupted the
  broadcast. Reconnecting… attempt 3 of 20 · next in 2 s*.
* **Back faster.** Dinbox asks the provider for a fresh link for the channel at once, then every 3
  seconds, for up to a minute. When it works: *The broadcast is back*. If it still doesn't work after
  a minute, the message suggests another channel. Changing the channel stops the retries.
* **Films (VOD) play.** The first fix12 build (version number 2060124) couldn't play films; the
  2060125 build fixes it, and the app offers it as an update by itself.
* **Smooth 4K (build 2060128).** 4K channels no longer stutter on Fire TV smart TVs (seen on a
  Toshiba). To keep the last picture for an outage, Dinbox copied the picture every 2 seconds; on
  these TVs that copy paused 4K video for about a second. Now 4K is not copied while it plays, only
  when the picture stops, so the frozen picture still works. HD was not affected.
* **The best quality (build 2060127).** Channels and films start straight at the best quality the
  device can play (before, ExoPlayer sometimes started low). Impossible frame rates some providers send
  (e.g. 90000) are ignored.
* **The best resolution (build 2060126).** Among the modes with the exact rate, Dinbox now picks the
  best resolution (for example 4K rather than 1080p). On the test TV it also tries the film mode Fire OS
  hides; if the TV doesn't accept it, it goes straight back to the previous mode.
* The app is smaller (53 MB instead of 85 MB): it only carries the versions for ARM processors, used
  by every Fire TV and Android TV box.
* Tested on a Fire TV Stick 4K (Fire OS 8): live and 4K channels, films, both audio languages,
  aspect ratio, 50 Hz; the stutter was gone in testing. 4K checked on a Toshiba Fire TV (Fire OS 7).

<a name="favourites"></a>
### fix11: favourites on the TV, hold OK, your own order

* **Favourites live on the TV.** On the first start, the favourites you already have at the provider
  are copied once. From then on the TV decides: what you add or remove is also sent to your provider
  account at once, and if the list there differs (changed on another device or in the official app),
  it is rewritten from the TV at the next start. The provider never changes the favourites on the
  TV.
* **Favourites survive the provider's changes.** Each one remembers its last 3 names and logos, so it
  follows a channel that was renumbered, renamed or given a new logo. An SD channel that disappears
  moves to its HD version. One that can't be found stays 90 days at the end of the list, grey and
  marked *unavailable*; if it comes back, it's normal again.
* **The buttons:**

  | Where | Button | What it does |
  |---|---|---|
  | Any channel or film list | **OK** | Play (always) |
  | Any channel or film list | **Hold OK** (half a second) | A menu: **Play**, **Add to favourites** or **Remove from favourites** |
  | Favourites (channels) | **Hold OK** | A menu: **Play**, **Move…**, **Remove**. *Move…* offers: up or down (then keep going with the arrows), first, last, free move (arrows, then OK), automatic order. Works with any remote |
  | Favourites (channels) | **Menu ☰** (Fire TV remote) | Change the order: *as in the channel list*, *by name*, *by date added*, *custom* |
  | Favourites (channels) | **⏪ / ⏩** (Fire TV remote) | Move the selected channel up or down |

  The lists update at once and the order is kept after a restart. The first 3 times you open
  Favourites, a message reminds you of the buttons.
* **Backup from a Windows PC** (favourites only): `installer\Backup-Favourites.bat` saves them,
  `installer\Restore-Favourites.bat` puts them back. The steps are in the
  [guide](installer/README.en.md#favourites).
* **A channel that sends an empty stream:** instead of an endless *Connection error*, a countdown
  retries every 10 seconds, 6 times, then says that channel isn't available right now.
* **The version shows on the start screen**, under the user ID, for example
  *Dinbox Reborn 2.6.1-fix12 (2060128)*.
* **On start**, Dinbox: 1. checks GitHub for a new version; 2. loads the channel list and sees what
  changed; 3. refreshes the favourites. If your favourites were affected, a short message tells you.
* **Automatic updates from GitHub.** On start (and every 12 hours while the app is open), Dinbox
  Reborn checks whether a new version is out. If so, a window offers **Update**, **Later** and
  **Skip**.
  * With **Update**, the file downloads straight from GitHub (the percentage shows on screen), is
    checked to be exactly the published one, then you press **Install**. Your login, settings and
    favourites stay.
  * **Once only**, Fire TV has to allow Dinbox to install apps: *Settings > My Fire TV > Developer
    Options > Install unknown apps > Dinbox*: **On**. The window shows you where and has a button
    that opens the setting. Fire TV closes Dinbox when you turn it on: open Dinbox again and the
    update carries on by itself.
  * Just one simple request goes to GitHub, with no data about you or the device. The update the
    provider's portal offers (which would bring back the official Dinbox) is switched off.

### fix10: aspect ratio that works, Fit by default, no media access

* **The same five options with both players, for channels and films:**

  | Option | What it does |
  |---|---|
  | Fit (default) | The whole picture, in its own shape, with black bars where needed |
  | Zoom | Fills the screen without stretching, cropping the edges |
  | Fill | Stretches the picture over the whole screen |
  | 16:9 | Picture forced to 16:9 |
  | 4:3 | Picture forced to 4:3, with bars left and right |

* Before, the options did nothing on VLC, piled up on top of each other and were forgotten at every
  channel. Now each option replaces the previous one, and your choice stays for every channel, film
  and after a restart. **Fit is the default** (Dinbox used to stretch the picture).
* **No access to photos and media files.** The app no longer asks for it and doesn't need it.

### fix9: every audio track in the menu, and sound on Eurosport 4K

* **The audio menu shows every track again.** On HLS channels (`.m3u8` links) only one track showed,
  for example only Romanian, although the channel also had English. Now all show and you can choose.
* **Sound on Eurosport 4K** and other channels with MP2 sound, which ExoPlayer can't play on Fire TV:
  the channel switches to VLC by itself and has sound.

### fix8: ExoPlayer first, VLC as fallback, best audio track for your speakers

* **ExoPlayer is the main player again.** If it can't play a channel, the channel starts again with
  **VLC** automatically; the next channel starts with ExoPlayer again.
* **The best audio track for what's connected.** Dinbox reads what the TV, soundbar or receiver
  accepts and plays the track with the most channels that really reach your speakers. It never
  changes the language, and the track you pick in the menu always wins.
* **Dolby passthrough with ExoPlayer too.**

### fix7: frame-rate switch and surround sound that really work on Fire TV

* **The TV stayed at 60 Hz** on Fire OS 8: fix7 asks for the matching display mode directly, as
  Amazon recommends. Tested: a 25 frames-per-second channel switches the TV to 4K at 50 Hz.
* **Sound was always stereo on Fire TV**, because VLC used a stereo-only audio output there. fix7
  moves it to the normal Android output, which passes Dolby and multichannel sound through.

### fix6: play the 5.1 track automatically (VLC)

Many channels (e.g. ProTV, HBO) have **a stereo track first, then a 5.1 one**, and VLC started the
first. fix6 switches by itself to the track with more channels **in the same language** (on a tie:
Dolby Digital Plus, then Dolby Digital, then DTS). Note: AAC 5.1 can't be passed through untouched;
it reaches a soundbar as 5.1 over HDMI or eARC, but as stereo over plain ARC.

### fix5: surround sound passthrough (VLC)

**Dolby Digital, Dolby Digital Plus (including Atmos), DTS and Dolby TrueHD** sound is sent untouched
to the TV, soundbar or receiver, which decodes it. On Fire TV it only worked from fix7.

### fix4: frame-rate matching that works on live channels

fix3 left the TV at 60 Hz on live channels, because it asked for the frame rate too early. fix4 asks
again in the first seconds, and if the stream doesn't say, it measures it from the frames played.

### fix3: VLC player and frame-rate matching (superseded by fix4)

* **VLC became the default player** (it was already in Dinbox, but switched off).
* **The TV follows the channel's rate:** 50 Hz for 25/50 frames per second, 59.94 Hz for
  29.97/59.94, 24 Hz for films. The wrong switch to 23.976 Hz on European channels was fixed.

### fix2: auto-reconnect

* **The black screen after the stream drops** is fixed: Dinbox reconnects to the same channel by
  itself (after 2, 4, 8, 16, then every 30 seconds, at most 8 tries in 5 minutes). Changing the
  channel stops the reconnect.
* **Timers left running:** every buffering started a new one without stopping the old one.

### fix1: memory-leak fix (not published as a release)

Dinbox played live TV through the system's built-in player, which on Fire TV piles up memory (about
9 MB a minute) until the app is force-closed. fix1 uses Dinbox's own ExoPlayer instead. Measured for
2 hours on 3 devices: memory stayed flat.

## Compatibility

* **Fire TV:** every Fire TV Stick (from the first generation to the 4K Max 2nd generation), Fire TV
  Cube and Fire TV televisions (Toshiba, Insignia, Omni, ...), with any Fire OS from 3 to 8.
* **Google TV and Android TV:** Chromecast with Google TV, Google TV Streamer, Nvidia Shield, Xiaomi
  Mi Box, Sony / Philips / TCL / Hisense televisions and other boxes, with Android 4.2 or newer.
* The new ExoPlayer (Media3) is used on Android 8 and newer; older ones use the old ExoPlayer. VLC is
  the fallback everywhere.
* 32- and 64-bit ARM processors (every TV and box above). From fix12 it no longer carries the x86
  versions, which only PCs and emulators use.
* Signed with APK signature schemes v1, v2 and v3.

## Install, update, uninstall

* **Install:** follow the **[guide for beginners](installer/README.en.md)**: on the TV with
  Downloader, or from a Windows PC with [`installer/Install-Dinbox.bat`](installer/), which fetches
  what it needs by itself.
* **Update:** automatically from the app, or by hand, installing the new version on top of the old
  one. You stay logged in.
* **Going back to an older version:** uninstall Dinbox first, then install the older version and log
  in again (Android won't install a lower version over a higher one).
* **Coming from the official Dinbox:** uninstall it first, because Dinbox Reborn is signed with a
  different key. You log in again; your account and subscription don't change.
* **Back to the official Dinbox:** uninstall Dinbox Reborn and install the official one (see the
  [guide](installer/README.en.md)). Official updates won't install over Dinbox Reborn.

## Check that it works (optional, for people who use adb)

While a live channel is playing:

```
adb shell dumpsys media.player | grep -c connId   # 0 = the system player isn't used (no memory leak)
adb shell dumpsys meminfo mediaserver             # stays at a few MB
adb logcat -s DinboxFix                           # player in use, audio tracks, frame rate, TV mode, reconnects
```

## Build it yourself

```
KS_PASS=your_password scripts/build.sh Dinbox-2.6.1-original.apk your_key.jks your_alias
```

The script decodes the original APK, applies the changes in [`patch/`](patch/), adds the new
players, sets the version, rebuilds and signs the app. Details in [docs/BUILD.md](docs/BUILD.md)
and, for every change, in [docs/TECHNICAL.md](docs/TECHNICAL.md).

The original APK and signing keys are **not** in this repository.

## Disclaimer

Dinbox belongs to its maker. Dinbox Reborn is an unofficial modification for personal use, not
affiliated with or approved by the maker; you use it at your own risk. The app contains no account
data: everyone logs in with their own account.
