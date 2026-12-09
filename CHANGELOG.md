Română: [istoricul versiunilor în română](README.md#istoric) · **English**

# Changelog

All versions are kept here, newest first; nothing is removed when a new version comes out.
Each version contains everything from the versions below it. Every published APK stays
downloadable (links below, and in [`releases/`](releases/) with [checksums](releases/SHA256SUMS)).
A plain-language summary is in the [README's version history](README.en.md#version-history), and the
code-level details in [docs/TECHNICAL.md](docs/TECHNICAL.md). Paste-ready GitHub release descriptions
for every version are in [docs/RELEASE-NOTES.md](docs/RELEASE-NOTES.md).

| Version | versionCode | Downloader code | Date | Status | Main player |
|---|---|---|---|---|---|
| fix11-beta | 2060120 | *soon* | 9 Dec 2026 | **latest (beta)**; tested on Fire OS 8 | ExoPlayer, VLC fallback |
| fix10 | 2060110 | **2480019** | 5 Dec 2026 | previous version (stable); tested on Fire OS 8 | ExoPlayer, VLC fallback |
| fix9 | 2060109 | **8127283** | 1 Dec 2026 | superseded (aspect ratio broken) | ExoPlayer, VLC fallback |
| fix8 | 2060108 | **7533711** | 1 Dec 2026 | superseded (VLC fallback never triggered) | ExoPlayer |
| fix7 | 2060107 | **4194790** | 1 Dec 2026 | tested on Fire OS 8 | VLC |
| fix6 | 2060106 | **4293104** | 1 Dec 2026 | superseded by fix7 | VLC |
| fix5 | 2060105 | **1307992** | 1 Dec 2026 | superseded | VLC |
| fix4 | 2060104 | **7785890** | 1 Dec 2026 | superseded | VLC |
| fix3 | 2060103 | **6545975** | 1 Dec 2026 | superseded (stayed at 60 Hz) | VLC |
| fix2 | 2060102 | **4700553** | 30 Nov 2026 | **long-tested fallback** | ExoPlayer |
| fix1 | 2060100 | - | 30 Nov 2026 | not published | ExoPlayer |

## 2.6.1-fix11-beta (versionCode 2060120) - 9 Dec 2026 - latest release (beta)
Download: [Dinbox-2.6.1-fix11-beta.apk](https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix11-beta/Dinbox-2.6.1-fix11-beta.apk)
Also contains everything from fix1 to fix10 (below).

* **Local favourites.** New class `dinboxfix.Favs` (JavaScript interface `DfxFav`, attached in `vy1.d`
  after Dinbox's own interface) and the page script `assets/dinboxfix/favs.js` (injected from
  `StbPlayer$d.onPageFinished`). The script wraps the portal's `App.data.request`: favourite writes
  (`settings/save` favorite_channel / unfavorite_channel, `video/settings/set` is_favorited, and the
  favourite part of `account/channels/update` from the *edit list* screen) are answered on the TV and
  not sent as they are; favourite flags in every channel and film list are replaced with the TV's own; the film
  Favorites genre is served locally. One-time import of the provider's favourites at the first start.
* **Matching across provider list changes:** each favourite keeps its ID, last 3 names and last 3
  logos/posters (96×96 / 80×120 WebP, all packed in one file) with a 64-bit difference hash; matched by
  ID + name/logo, then name, looser name (SD→HD), unique logo; unmatched ones are kept 90 days as greyed
  placeholder entries (`⊘ … — unavailable`, no stream, requests answered `{error:404}`).
* **Hold OK = add/remove favourite on any list:** Dinbox's Java side already turns a long OK into the
  page call `onLongKeyEnter()`; the script routes it to the highlighted channel (`getSelectedChannel`) or
  film (`getSelectedVideo`). Centered fading message; lists rebuilt at once with the cursor kept
  (`refreshChannelList(true,false,false,true)`, `refreshChannelsMenu(true)`).
* **Favourites order (channels):** list / name (Romanian collation) / date added / custom, applied in
  place to the portal's Favorites list; Menu (`onAppKeyEvent(82)`) cycles it, ⏪/⏩ (89/90) move a channel.
* **Favourites backup:** `dinboxfix.FavsProvider` (`content://tv.dinboxtv.stb.dinboxfix/store` and
  `/thumbs`, permission `android.permission.DUMP`, so adb only), used by
  `installer/Backup-Favourites.bat` and `Restore-Favourites.bat`.
* **Empty stream:** an HLS playlist with no tags (ExoPlayer `ParserException` "could not identify any
  tags") no longer switches to VLC or reaches the portal; `ExoPlay.Empty` shows a countdown and retries
  every 10 s, 6 times, then a timeout message (hooks in `w10.i`, `w10.stop`, `w10.release`).
* **Version label** (`Favs.version()`) under the user ID in the start screen's top bar.
* **Hold OK = a menu (rule, 9 Dec), any remote** (`favs.js`, `Profiles.choose`): in channel Favorites
  Play / Move… / Remove; Move… = Up, Down, To the top, To the bottom, Free move (capture-phase `keydown`/`keyup`:
  38/40 move, 13/23 end, other keys end and pass; the OK `keyup` that picked a line is swallowed for 0.8 s),
  Sort (4 modes). In any other list (channels, films): Play / Add or Remove from favourites (from the item's
  flag). Play = the screen's `key_enter` (else a synthetic OK). Short OK unchanged (plays). Favorites is checked
  before the start screen (on some boxes the user ID stays visible in the lists), for hold OK and Menu; on the
  start screen hold OK with nothing highlighted opens the profiles, and the item menu there has a Profiles line.
  Menu and ⏪ ⏩ stay as Fire TV shortcuts. Tip text v4.
  Grid layout (Google TV Streamer, Xiaomi show Favorites as tiles): moving is by channel id (`moveFav`), and
  the highlight is brought back by checking `getSelectedChannel()` after each key (up/down, else left/right,
  else one row and along it), so up/down that jump a whole row no longer move a different channel next time.
  Move mode takes all four arrows (DOM 37–40 and Android 19–22); menu Up/Down = one step, then move mode.
  Test: `tests/remote-sim.js` (32 cases, incl. a 3-column grid).
* **Favourite profiles + provider sync** (`favs.js` store v2, `dinboxfix.Profiles`, `dinboxfix.Dialogs`): the
  store keeps `profiles[]` (`p1` = main), the active profile's lists are `S.ch/S.vod/S.order`; v1 stores
  become profile "Principal". Menu (82) on the start screen opens a native profile window (select / new /
  rename with an EditText / delete with confirmation); "Who's watching?" at start with 2+ profiles. Only
  `p1` syncs with the provider: three-way merge against `S.sync` (provider at the last sync) using the
  provider's raw `is_favorited` flags in each `channel/list` answer and a paged `video/list favorited_only`
  at start; local changes sent with `settings/save` (favorite_channel / unfavorite_channel) and
  `video/settings/set` (is_favorited) through the unwrapped request; first sync = union; a provider loss of
  3+ and half (or all of 2+) is treated as a reset and sent back. Native windows are queued so the update
  and profile windows never overlap. Test: `tests/profiles-sim.js` (24 cases).
* **Start-up order:** update check (from `Favs.attach`), then the first `channel/list` (held by `favs.js`
  until the check is done, max 8 s) compared with the last start's list (new/gone/renamed/broken), then
  favourites matched and refreshed; a centered message if favourites moved or became unavailable.
* **Self-update from GitHub** (`dinboxfix.Updater`, patch `0012-self-update.diff`): first thing at start,
  then every 12 h, one GET to `api.github.com/repos/tassadaru/Dinbox-Reborn/releases/latest`.
  The release text carries `<!-- dinbox-reborn-update versionCode=N sha256=H -->` (written by
  `scripts/release-notes.py`); without it, a higher fix number in the tag plus the asset's GitHub
  `digest` count. If N > installed versionCode, the start-screen label adds *Actualizare disponibilă*
  and an AlertDialog offers Update / Later / Skip (skip stored per versionCode). Update streams the
  APK into a `PackageInstaller` session (no copy in storage), checks the SHA-256, commits; Fire OS's
  install screen asks for confirmation. Fire OS kills the app when *Install unknown apps* is turned on,
  so the verified session is saved and re-offered at the next start without downloading again. Manifest: `REQUEST_INSTALL_PACKAGES`. The portal's own
  updater (`i6.updateApp`, downloads whatever APK the provider points to) is off:
  `bool/isAutoupdaterEnabled` = false.
* Patches `0011-local-favourites.diff` and `0012-self-update.diff`; sources `patch/Updater.java`, `patch/Favs.java`, `FavsProvider.java`, `ExoPlay.java`,
  `favs.js`; simulation test `tests/favourites-sim.js` (node).

## 2.6.1-fix10 (versionCode 2060110) - 5 Dec 2026 - previous version (stable)
Download: [Dinbox-2.6.1-fix10.apk](https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix10/Dinbox-2.6.1-fix10.apk) · Downloader code **2480019**
Also contains everything from fix1 to fix9 (below).

* **Aspect ratio for both players, live and VOD.** New class `dinboxfix.Aspect`: one list of five
  modes (`RESIZE_MODE_FIT`, `_ZOOM`, `_FILL`, `_16_9`, `_FIXED_4_3`) reported by `w10` and `zu1`; old
  names normalised (`FIXED_WIDTH`/`FIXED_HEIGHT` -> Fit). The app sizes the video view inside its
  container from the video's display ratio and the mode: ExoPlayer's `AspectRatioFrameLayout` (set to
  fill the given size; `setAspectRatio` now reports the ratio to `Aspect`), VLC's SurfaceView via the
  previously empty `zu1.onNewVideoLayout`. Zoom covers the screen and, when the picture already fills
  it, zooms in by 4/3.
* Fixed: per-player lists with different names (unknown names fell back to stretch, no 4:3/16:9 on
  ExoPlayer); the choice lost at every channel change (`rx0.E` never stored it); VLC options doing
  nothing (layout callback ignored) and stacking (2x zoom kept); VLC forcing 16:9 in
  `onSurfacesCreated`.
* **Fit is the default** (Dinbox used Fill), also in the preview window (`rx0.C`). The choice is
  saved (`aspect_mode_v2`) and restored at start.
* **No storage / media access:** `READ_EXTERNAL_STORAGE` and `WRITE_EXTERNAL_STORAGE` removed from the
  manifest (Android drops an earlier grant on update), `disableReadWritePermissionRequest` = true. Dinbox
  only used it for a device-ID file on shared storage; it now uses its in-app ID, as with Deny. A device
  that had allowed access may get a different device ID.
* Tested on a Fire TV Stick 4K (Fire OS 8): ExoPlayer and VLC, live, preview window and a 2.40:1 VOD
  (Fit 1920x800, Zoom 2592x1080, 4:3 1440x1080, 16:9 and Fill full screen).

## 2.6.1-fix9 (versionCode 2060109) - 1 Dec 2026 - superseded by fix10
Download: [Dinbox-2.6.1-fix9.apk](https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix9/Dinbox-2.6.1-fix9.apk) · Downloader code **8127283**
Also contains everything from fix1 to fix8 (below).

* **All audio tracks of HLS streams reach the player.** ExoPlayer 2.14's TS reader identified HLS
  elementary streams by stream type (one AAC track survived, the lowest PID), and
  HlsSampleStreamWrapper (`j90`) mapped audio by type to one sample queue. fix9 gives audio streams
  a PID-based track ID in HLS mode (`xk1$b`, `HlsTracks.tsTrackId`) and an own sample queue for every
  extra audio track before the wrapper is prepared (`j90.o`, `HlsTracks.track`); the first audio
  track keeps the type-mapped queue, so variant switching works as before. Dinbox's audio menu lists
  all of them again; the automatic best-track choice of fix8 still applies.
* **VLC fallback now triggers.** fix8 learned the channel link in `rx0$c.b`, which only the native
  player path uses; ExoPlayer and VLC start through `rx0.D(url)`. `ExoPlay.onPlay` is now also called
  from `rx0.D`. Tested: Eurosport 4K (HEVC + two MP2 tracks, `support=1` in ExoPlayer) switches to
  VLC, which plays the English MP2 track; 4K @ 50 Hz.
* Log: every track found (type, MIME, channels, language, support level), every ExoPlayer state and
  every ExoPlayer error.
* Known problem (fixed in fix10): aspect-ratio options didn't work properly with either player.

## 2.6.1-fix8 (versionCode 2060108) - 1 Dec 2026 - superseded by fix9
Download: [Dinbox-2.6.1-fix8.apk](https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix8/Dinbox-2.6.1-fix8.apk) · Downloader code **7533711**
Also contains everything from fix1 to fix7 (below).

* **ExoPlayer is the main player, VLC the fallback.** `no1.d()` always returns `exoplayer` (the
  portal re-applies its saved player via `_settingsset` at every start). On an ExoPlayer renderer
  error, a parser error (ParserException), "media not supported", or a stream whose audio or video
  tracks are all unplayable, the channel is replayed with VLC (`libvlc_mediacodec`); the next
  channel returns to ExoPlayer.
* **Audio track by output capability:** reads the HDMI audio plug info and `AudioDeviceInfo`
  (passthrough encodings, PCM channel counts) and the Android/Fire TV surround setting, then
  selects the playable track with the most channels reaching the speakers; a native stereo track is
  preferred to a downmixed multichannel one on stereo outputs. Same-language or unlabelled tracks
  only; an explicit selection from Dinbox's menu is kept.
* **ExoPlayer extension renderer mode ON** (platform decoders and passthrough first, FFmpeg as
  fallback) instead of PREFER, which decoded Dolby to PCM.
* **ExoPlayer's own `Surface.setFrameRate` hint disabled**; `dinboxfix.FrameRate` handles both
  players (stream frame rate, or measured from ExoPlayer's decoder counters).
* Tested on a Fire TV Stick 4K (Fire OS 8): ExoPlayer starts, 25 fps channel -> 4K @ 50 Hz.
* Known problems (fixed in fix9): the VLC fallback never triggered; HLS channels exposed only one
  audio track to ExoPlayer, so Dinbox's audio menu had nothing to choose.

## 2.6.1-fix7 (versionCode 2060107) - 1 Dec 2026 - last VLC-only version
Download: [Dinbox-2.6.1-fix7.apk](https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix7/Dinbox-2.6.1-fix7.apk) · Downloader code **4194790**
Also contains everything from fix1 to fix6 (below).

* **Frame-rate switch works on Fire OS 8.** Fire OS ignores `Surface.setFrameRate`, so the TV
  stayed at 59.94/60 Hz with fix3 to fix6 on Android 11+ Fire TVs. fix7 also sets the window's
  `preferredDisplayModeId` to the same-resolution mode whose refresh rate is an exact multiple of
  the stream's frame rate (Amazon's documented method), on every Android 6+ device. Tested on a Fire
  TV Stick 4K (Fire OS 8): 25 fps channel -> 3840x2160 @ 50 Hz.
* **Surround audio on Fire TV.** libVLC forces OpenSL ES (stereo, no passthrough) on any device whose
  brand or manufacturer is Amazon, so fix5's passthrough and fix6's 5.1 track never reached the
  soundbar on Fire TV. fix7 passes `--aout=android_audiotrack`. Tested: the player now runs through
  `android.media.AudioTrack`.

## 2.6.1-fix6 (versionCode 2060106) - 1 Dec 2026 - superseded by fix7 (stereo only and 60 Hz on Fire OS 8)
Download: [Dinbox-2.6.1-fix6.apk](https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix6/Dinbox-2.6.1-fix6.apk) · Downloader code **4293104**
Also contains everything from fix1 to fix5 (below).

* **Automatic surround track:** a few seconds after a channel starts, if another audio track in the
  same language has more channels (5.1 vs stereo), it is selected. At equal channels, E-AC-3 >
  AC-3 > DTS. The language is never changed. Fixes channels such as ProTV / HBO playing their
  stereo track although a 5.1 track exists.
* Diagnostics (tag `DinboxFix`): every audio track (codec, channels, rate, language) and the HDMI
  output's accepted encodings and channel counts, plus the Fire TV surround setting.

## 2.6.1-fix5 (versionCode 2060105) - 1 Dec 2026
Download: [Dinbox-2.6.1-fix5.apk](https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix5/Dinbox-2.6.1-fix5.apk) · Downloader code **1307992**
Also contains everything from fix1 to fix4 (below).

* **Surround sound passthrough:** VLC now sends Dolby Digital (AC-3), Dolby Digital Plus (E-AC-3,
  including Atmos), DTS, DTS-HD and Dolby TrueHD untouched to the TV, soundbar or AV receiver, when
  the HDMI device supports them (`MediaPlayer.setAudioDigitalOutputEnabled(true)`). Other formats
  are decoded to up to 8 channels.
* The device's surround setting (Fire TV *Surround Sound*, Google TV *Surround sound formats*)
  decides; *Stereo* / *Never* turns passthrough off.

## 2.6.1-fix4 (versionCode 2060104) - 1 Dec 2026
Download: [Dinbox-2.6.1-fix4.apk](https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix4/Dinbox-2.6.1-fix4.apk) · Downloader code **7785890**
Also contains everything from fix1 to fix3 (below).

* Frame-rate matching now works on live channels. fix3 left the TV at 60 Hz: it read libVLC's track
  info once, at video start, before libVLC knew the frame rate, and libVLC's Java side cached that
  empty answer.
* fix4 retries for about 12 s, clearing the track cache each time. If the stream states no frame
  rate, it measures the decoded frame rate over about 3 s and snaps it to 23.976 / 25 / 29.97 / 50 /
  59.94 fps.
* Detailed logging with the tag `DinboxFix`.

## 2.6.1-fix3 (versionCode 2060103) - 1 Dec 2026 - superseded by fix4 (frame-rate switch did not work on live channels)
Download: [Dinbox-2.6.1-fix3.apk](https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix3/Dinbox-2.6.1-fix3.apk) · Downloader code **6545975**
Also contains everything from fix1 to fix2 (below).

* **VLC is the default player** (`libvlc_mediacodec`): Dinbox's built-in libVLC 3.0.15 with hardware
  decoding (MediaCodec) and VLC's own software decoders as fallback (FFmpeg, dav1d AV1, AC-3/E-AC-3,
  DTS, ...). Existing installs switch on first start (`overrideActivePlayer`).
* **Frame-rate matching**: when the video starts, the stream's real frame rate (from libVLC) is sent
  to the display: 25/50 fps (PAL/SECAM) -> 50 Hz, 29.97/59.94 (NTSC) -> 59.94 Hz, 23.976/24 -> 24 Hz.
  Android 11+: `Surface.setFrameRate`; Android 6-10 (Fire OS 6/7): best matching display mode.
* ExoPlayer (fallback only) no longer sends frame-rate hints (it requested 23.976 Hz for PAL streams).

## 2.6.1-fix2 (versionCode 2060102) - 30 Nov 2026 - long-tested fallback
Download: [Dinbox-2.6.1-fix2.apk](https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix2/Dinbox-2.6.1-fix2.apk) · Downloader code **4700553**
Also contains fix1 (below).

* **Auto-reconnect.** When a live stream fails (network, IO, behind live window, decoder), the
  app reconnects to the same channel by itself: up to 8 tries in 5 min, waiting 2/4/8/16/30 s
  between them. Before, the screen stayed black until a channel change.
* HTTP status errors (402/403/404/5xx) are still handed to the portal, which fetches a fresh link.
* Fixed a timer thread leak during buffering (`StbPlayer.a1` / `e1`).
* New version number, so it updates in place over fix1 builds signed with the same key.

## 2.6.1-fix1 (versionCode 2060100) - 30 Nov 2026
Not published as a release (it kept the original version number); fix2 replaced it the same day.

* ExoPlayer is the default player (`defaultActivePlayer=exoplayer`, `overrideActivePlayer=true`).
  This fixes Fire OS `mediaserver` growing by about 9 MB/min with the native player.

## 2.6.1 (versionCode 2060100) - original vendor release
Not included in this repository.
