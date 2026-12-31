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
| fix14 | 2060208 | **8762180** | 31 Dec 2026 | **latest** (4K stand-in, joined by sound, audio per channel) | ExoPlayer, VLC fallback |
| fix13 | 2060170 | **4476252** | 26 Dec 2026 | previous version (the SD version stands in, reserves) | ExoPlayer, VLC fallback |
| fix12 | 2060128 | **4686929** | 15 Dec 2026 | tested on Fire OS 8 (Media3 1.11.1, libVLC 3.7.8) | ExoPlayer, VLC fallback |
| fix11 | 2060122 | **9482754** | 11 Dec 2026 | tested on Fire OS 8 | ExoPlayer, VLC fallback |
| fix10 | 2060110 | **2480019** | 5 Dec 2026 | tested on Fire OS 8 | ExoPlayer, VLC fallback |
| fix9 | 2060109 | **8127283** | 1 Dec 2026 | superseded (aspect ratio broken) | ExoPlayer, VLC fallback |
| fix8 | 2060108 | **7533711** | 1 Dec 2026 | superseded (VLC fallback never triggered) | ExoPlayer |
| fix7 | 2060107 | **4194790** | 1 Dec 2026 | tested on Fire OS 8 | VLC |
| fix6 | 2060106 | **4293104** | 1 Dec 2026 | superseded by fix7 | VLC |
| fix5 | 2060105 | **1307992** | 1 Dec 2026 | superseded | VLC |
| fix4 | 2060104 | **7785890** | 1 Dec 2026 | superseded | VLC |
| fix3 | 2060103 | **6545975** | 1 Dec 2026 | superseded (stayed at 60 Hz) | VLC |
| fix2 | 2060102 | **4700553** | 30 Nov 2026 | **long-tested fallback** | ExoPlayer |
| fix1 | 2060100 | - | 30 Nov 2026 | not published | ExoPlayer |

## 2.6.1-fix14 (versionCode 2060208) - 31 Dec 2026 - latest release
Download: [Dinbox-2.6.1-fix14.apk](https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix14/Dinbox-2.6.1-fix14.apk) · Downloader code **8762180**
Also contains everything from fix1 to fix13 (below). In plain words: [README](README.en.md#fix14). Code: `patch/0015-same-moment-audio-memory.diff`,
`patch/Fix13.java`, `ListBridge.java`, `Seam.java`, `Grow.java`, `AudioMemory.java`, `AudioTee.java`, `favs.js`; explained in [TECHNICAL §20](docs/TECHNICAL.md).

### What the provider does (measured 28-31 Dec)
* The 402 comes about 2 hours after a channel was opened, as in fix13's tests. A channel left alone for 35 s or more while **another channel was really loaded**, and then asked only
  with a **fresh link**, answered at the first question every time. Left alone for 30 s or 38 s without that, it was still refused.
* Each channel has its own clock: `EXT-X-PROGRAM-DATE-TIME` of two versions of the same broadcast differ by up to about 17 s, in both directions. How early a piece arrives says little about it.
* Some lists stop moving for a while but keep answering 200.
* A programme that is still on air is delivered as a finished recording (`EXT-X-ENDLIST`).

### Added
* **HD stand-in for 4K channels** (`hdMatch` in favs.js): the one HD channel of the same brand whose guide entry has the same title, start and end. 4K still grows its reserve meanwhile.
* **Joined by sound** (`Seam`, `Fix13.look/listen/cut`, `ListBridge.exact/keys`): the AAC of both channels as 4 kHz mono, compared by FFT; the other channel starts at the picture key (every 2 s)
  nearest to that moment. Measured 25-40 s after opening, 20 s later once more, then every 45 min, so it is known at a cut. Below 45% likeness: joined by programme time as in fix13.
* **Late SD versions** (more than 6 s): reserve of the delay + 10 s (at most 45 s, at 0.99), and the running reserve is used down to 7 s before the switch.
* **Cut without a stand-in** (`Src.visit`, `DfxFavs.otherLink`): 38 s rest (`QUIET_MS`, 30 s in fix13), a few pieces of an ordinary SD channel are loaded and thrown away meanwhile, then only a fresh link is asked.
* **A list that stands still** (`Link.frozen`, `Src.thaw`): nothing new for 13 s and less than 16 s in reserve = a fresh link, else the stand-in; back when the channel has 2 new pieces.
* **Slow and lost pieces** (`Src.slow`, `ListBridge.gone`): a piece that isn't nearly there after 8 s is asked for again on a new connection (the rest of it); pieces that answer 404 are skipped.
* **Audio track per channel** (`AudioMemory`, prefs `snd_<channel id>`). A pick in the audio menu changes only that channel; the portal's own single language no longer overrides it.
* **"From the beginning" / "Back to live"** in the hold-OK menu in full screen, on channels with recordings.
* **`Grow`**: recordings of programmes still on air stay open and grow.

### Fixed
* **Eurosport 4K had no protection in fix13:** its link is the media playlist itself, and the recovery only started below a master playlist (`Link.direct`).
* **A stand-in with one audio track froze the picture** when the second track was selected. `AudioTee` feeds the only track to every audio queue until the channel's own pieces are back.
* **Pause / rewind on live TV** (a fault of the portal): it took the first programme of the provider's answer as the one on air, or got an empty answer. One press went back 79 min on one channel.
* **Resume** goes on from the moment on screen (the portal assumed 25 s behind live; it can be about 70 s since fix13). Rewind after a resumed pause works.
* A lost seek after opening a long recording is repeated once; the time bar is put right.

### Tested (Fire TV Stick 4K, Fire OS 8)
* **9 real 2-hour cuts** (30-31 Dec): Eurosport 4K x4, Digi 4K x3, TVR 1 HD, one more HD channel with a late SD version. 7 hidden: 0.3-0.9 s skipped at the change and repeated on the way back, or
  18 s skipped without a stand-in. The two that showed (29 s and 4 s, both without a stand-in) came before `Src.visit`; the two after it were hidden, with about 27 s of reserve left.
* Staged 60 s cuts on 9 HD channels and Eurosport 4K: 0.3-0.9 s with the reserve ready; 6-10 s repeated when cut 90 s after opening a channel with a late SD version.
* The decoded sound was recorded and checked (language, gaps, repeats): no underruns, picture against sound about 25 ms.
* Pause, resume, rewind, from the beginning, back to live, end of a recording, a film, favourites, 20 fast channel changes (144 MB).
* `tests/`: fix14 page logic 61, fix13 30, favourites 25, remote 32, sync 12, fresh link 6, `ListBridge` 39, `Seam` 17, `Grow` 15, `AudioMemory` 15, `Sessions` 15, `AudioTee` 8, all passed.

### Known limits
* The reserve needs time: about 25 min on 4K, up to 75 min on other channels without a stand-in, 10-25 min with a late SD version. An earlier cut can still show.
* Digi 4K has no guide: no stand-in, no pause. A wrong guide entry can bring in an HD channel with another programme.
* Channels with a late SD version play about 10 s further behind live.
* Not tested: Dolby channels, the VLC fallback, and other devices than the one above.

## 2.6.1-fix13 (versionCode 2060170) - 26 Dec 2026
Download: [Dinbox-2.6.1-fix13.apk](https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix13/Dinbox-2.6.1-fix13.apk) · Downloader code **4476252**
Also contains everything from fix1 to fix12 (below). In plain words: [README](README.en.md#fix13). Code: `patch/0014-hidden-interruptions.diff`,
`patch/Fix13.java`, `ListBridge.java`, `Load.java`, `Sessions.java`, `favs.js`; explained in [TECHNICAL §19](docs/TECHNICAL.md).

### What the provider does (measured 24-26 Dec)
* The stream list of a channel answers HTTP 402 about 2 hours after a session of that channel began, for 25 to 78
  seconds; it then works again with a new link. As far as we can tell it hits **the channel**, not the account: the same channel in SD answers at once (every time so far).
* Asking all the time seems to make a refusal longer: after 35 s of silence HD answered at the first question in all
  the cuts seen at night, while constant asking met refusals of 55 s and more.
* The live list holds 4 pieces of 6 s. A piece answers 404 as soon as it leaves the list, so at most 20-24 s can be in reserve at the start.
* HD and SD lists share one clock (`EXT-X-PROGRAM-DATE-TIME`), 1.7 s apart in piece boundaries.

### Added
* **SD stand-in inside the same player** (`Fix13.Src`, `Fix13.Link`, `ListBridge`). On an HTTP error of the list: one fresh HD link; if refused too, the page gives
  the SD twin's link (`DfxFavs.twinLink`, twin = same name without "HD", exactly one match, not PIN-locked) and its pieces are handed to the running player.
  HD rests for 35 s (`REST_MS`), then is asked once every 35 s (70 s after the 4th time); after 3 refusals a RO/EN note says why the picture is softer.
* **Up to 6 requests for the SD link**, 1.5 s apart, with HD left alone meanwhile (a lost answer cost 11 s of frozen picture in one real cut).
* **`ListBridge`: one endless list for the player.** The provider's list is passed on untouched until something breaks it (pieces gone after a refusal, a jump in its
  times, another source). Then the player gets our own list: numbers go on without a hole, `EXT-X-DISCONTINUITY` at every seam, sources joined by programme time. Keys, maps and byte ranges are kept.
* **`Load`: up to 90 s of live reserve** (Media3 stops at 50 s), at most 150 MB or 40% of the app's memory. Films and recordings as before.
* **Reserve building.** Channels without an SD twin play slower until the lowest reserve of the last 8 s reaches the goal: 65 s at 0.99; 4K (more than 1088 lines) 65 s at 0.97;
  sport 32 s at 0.97, 62 s in the 30 minutes before a possible session end (`Sessions` keeps every opening as a possible start), and back at 1.03. It stops at what fits in memory.
  Sport = the provider's sports categories, or the name.
* **Silent recovery** from list errors and short network drops: a fresh link is fetched while the picture plays from the reserve. After a 402 without a twin the provider is asked only every 30 s (`QUIET_MS`).
* **HD to SD channel change with a watcher** when HD stays down (12 s frozen, 15 s never started, or an empty stream): a real channel change through the portal, HD checked every 30 s (fresh link, list moving on, a piece downloads),
  back after 3 good checks; longer waits if HD fails again soon.
* **Guard for a picture that stands still**: 5 s without movement with more than 4 s in reserve restarts the channel.
* **Last picture on channel change** (up to 1080p), **display mode at app start** and **each channel's frame rate remembered**.
* **Categories** for AMC, Diva, Film Cafe, Film Cafe HD, FILMBOX+love&crime, DW HD ENG and Maria TV, on this TV only; the provider's own assignment wins.
* **Expired authorization key**: *Refresh* pressed once, never twice within 2 minutes. Not seen on a TV yet.

### Fixed
* **The picture froze for good after a `DISCONTINUITY`** on channels with 2 or more audio tracks. The bug was in our own Media3 change (one queue per audio track, fix9/fix12): the new extractor put
  audio track 1 into track 2's queue, so the chosen track got nothing. `HlsSampleStreamWrapper.dinboxAudio` now keeps one queue per audio ID.
* **fix12's kept picture was covered** by Dinbox's own black `shutter_view`; it now lies above it.
* **Picture squeezed for 0.15 s** at HD/SD seams: the new shape is applied 0.3 s later, with the picture it belongs to.
* **A jump in the provider's times** after an outage stopped the picture; it is bridged now.
* The portal's wait before opening a channel: 0.5 s → 0.2 s.
* Timeout for anything that hasn't started playing yet (films, recordings, a first opening): 10 s (8 s before).

### Tested (Fire TV Stick 4K, Fire OS 8)
* 12 h overnight on one HD channel: 6 real cuts, 5 completely hidden, one 11 s freeze (the lost SD answer, fixed since). 25.8-26.5 s behind live, memory 111-121 MB, 396 of 581,000 frames dropped.
* Staged 60 s refusals on three HD channels: no buffering, lowest reserve about 10 s, HD back after 72-81 s; also with the first two SD answers lost.
* 4K HEVC 50 fps: 11 of 11,900 frames dropped, 57 °C; a staged refusal 40 s after opening froze for 46 s (known limit).
* Torture run of 16 minutes (random zapping, 4K zapping, home and back, menus, cut-short starts, a refusal in the middle of it): no crash, no freeze, highest memory 200 MB, 140 MB afterwards.
* `tests/`: fix13 page logic 30, favourites 25, remote 32, sync 12, fresh link 6, `ListBridge` 34, `Sessions` 15, all passed.

### Known limits
* 4K channels have no SD twin: a cut before the reserve is full still shows (up to a minute, with the message).
* A channel opened during a refusal gets no stand-in; it starts when the refusal ends.
* The SD twin may lack the second audio language; the guard then restarts the channel.
* Not tested: films (the provider's film servers answered 404 for all 8 titles tried on 26 Dec), Dolby channels, the VLC fallback, and other devices than the one above.

## 2.6.1-fix12 (versionCode 2060128) - 15 Dec 2026
Download: [Dinbox-2.6.1-fix12.apk](https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix12/Dinbox-2.6.1-fix12.apk) · Downloader code **4686929**
Also contains everything from fix1 to fix11 (below).

* **Smooth 4K on Fire TV smart TVs (build 2060128, 15 Dec):** 4K channels (HEVC 3840x2160, 50 fps) stuttered
  badly on a Toshiba Fire TV (AFTBOXE1, Fire OS 7, MediaTek/MStar video chip). The frozen-picture copy
  (`ExoPlay.Reconnect.FRAME`, `PixelCopy` every 2 s) goes through the TV's video chip there and held 4K video for about
  a second (`vsyncbridge: render interval large than 200 ms`, frames flipped ~1 s late); Media3 then found its frames
  more than 0.5 s late, dropped to the next keyframe and flushed the decoder about 1 s after every copy. HD was not
  affected. New `dinboxfix.FrameCopy` (`patch/FrameCopy.java`) decides when to copy: no regular copies while the
  video (Media3 `Player.getVideoSize`) is above 1920x1088; regular copies every 2 s only while each takes at most
  300 ms (one slower copy stops them until the app restarts); one copy when a playing channel starts buffering
  (state 3 → 2), so the frozen picture still works. Log: `frame copy: ...`. On the Toshiba, the same 4K channel
  played with no decoder flushes and no held frames (before: one every 2 s).
* **Highest quality (build 2060127, 15 Dec):** films looked much worse on Media3. The provider's HLS playlists state
  `FRAME-RATE=90000` (the 90 kHz clock); Media3 then rates every variant as exceeding the decoder's capabilities,
  which breaks quality selection. `HlsPlaylistParser` (in `media3-1.11.1-dinbox.diff`) now ignores frame rates
  outside 0–240 fps, and `M3Player` sets `setForceHighestSupportedBitrate(true)`: always the best variant the
  device can decode, no low start. VLC gets `:adaptive-logic=highest` for every channel and film
  (`VlcCompat.media`). The track log shows each video variant's bitrate. Also confirmed on the tested Fire TV:
  Fire OS refuses the hidden film mode (`film mode: not accepted ... back to the previous mode`).
* **Best-resolution display mode, guarded film-mode attempt (build 2060126, 15 Dec):** `FrameRate.apply` no longer
  limits the search to the current resolution: among the modes with the exact rate it takes the highest
  resolution, then the smoother multiple (50 Hz over 25 Hz), then the current resolution. When no visible mode
  matches, it logs the modes the app sees. Fire OS hides the film modes (23.976/24/25/29.97 Hz) from
  `getSupportedModes()` while "Match Original Frame Rate" is off; `tryHiddenFilmMode` requests the 4K film mode
  by number **only** when the visible mode table is exactly the tested TV's (ids 1,2,3,5,6,7,12,17), checks
  the TV's mode 5 s later and restores the previous mode (and stops trying for the session) if it isn't the
  exact rate. Log: `film mode: ...`.
* **Films (VOD) play again (rebuilt 14 Dec, versionCode 2060124 → 2060125 so the in-app updater offers it):**
  the first fix12 build failed on films and kept retrying. Two causes: (1) some films report a nonsense frame
  rate (90000 fps), Media3 marks such a track "exceeds the decoder's declared limits", and `M3Player` counted that
  as unplayable and switched to VLC; it now uses `isTrackSupported(i, true)` like its track selector (which already
  allows exceeding capabilities); (2) libVLC 3.7.8's Java 11 classes use nest-based private access (inner classes
  calling each other's private members), which ART refuses (`IllegalAccessError` in `AWindow`), so VLC could not
  start; `patch/libvlc/tools/NestFix.java` (in `scripts/build-libvlc.sh`) opens those 18 fields and 30 methods to
  the package, as Java 8 compilers did. Audit of the built APK: no cross-class private access left in libVLC or Media3.

* **Media3 1.11.1 (current ExoPlayer) as the main player on Android 8+** (`dinboxfix.M3Player`, in
  `classes2.dex` = `patch/media3/classes2.dex`, rebuilt by `scripts/build-media3.sh` from the GitHub
  sources of androidx/media 1.11.1 and Guava 33.3.1; lambdas backported with ProGuard 7.6.1, a few Java 8
  static interface calls redirected to `dinboxfix.J8`, dexed for Android 5+). `rx0.B("exoplayer")` asks
  `ExoPlay.newExo()`; on Android < 8 or any start failure Dinbox's ExoPlayer 2.14.1 (`w10`) is used as before.
  M3Player implements Dinbox's player interface (`fp1`): renders into Dinbox's PlayerView surface, state
  codes, audio/subtitle menus, seek/pause, error reports; HLS links with chunkless preparation, TS links
  with flags 9. All fixes are kept: `media3-1.11.1-dinbox.diff` gives every HLS audio language its own
  track (as fix9 did for 2.14), Aspect via `AspectRatioFrameLayout.setAspectRatio`, best audio for the
  output (`ExoPlay.Caps`), exact frame rate from Media3's `VideoFrameMetadataListener`, Media3's own
  frame-rate hint off, frozen picture/fresh link (`ExoPlay.Reconnect`), empty-stream countdown and VLC
  fallback (`ExoPlay.m3Error`, errors 3xxx–5xxx or no playable audio/video), "behind live window" jumps
  back to live. Subtitles are drawn in a simple text line. Tested 14 Dec on two Fire TV Sticks 4K (Fire OS 8): live
  HLS 1080p25 with two audio languages, 50 Hz, aspect, audio menu.
* **libVLC 3.7.8 (VLC 3.0.25) instead of Dinbox's libVLC 3.0.15**, from VideoLAN's official
  `org.videolan.android:libvlc-all` 3.7.8 on Maven Central (build step 3c downloads it and checks its SHA-256).
  Native libraries (libvlc, libvlcjni, libc++_shared) and lua/hrtfs assets from the package; its Java classes
  (Java 11) converted for Android 5+ by `scripts/build-libvlc.sh` (ProGuard 7.6.1 backport + dx) into
  `patch/libvlc/libvlc-3.7.8.dex`. Every libVLC method, field and listener used by Dinbox (`zu1`) and the
  fixes exists with the same signature, except Dinbox's own `MediaPlayer(ILibVLC, String deinterlaceMode)`:
  `dinboxfix.VlcCompat` creates the player with `MediaPlayer(ILibVLC)` and gives the mode to each channel as
  `:deinterlace=1 :deinterlace-mode=<mode>`. `patch/libvlc/R/` maps libVLC's resource names to the ids Dinbox
  already has. x86/x86_64 libraries removed (only PCs and emulators use them): APK 53 MB instead of 85 MB,
  under GitHub's 100 MB file limit. Log: `player: VLC (libVLC 3.7.8, VLC 3.0.25)`.
* **Frozen picture instead of a black screen** (`patch/0013-frozen-stream-reconnect.diff`, class
  `dinboxfix.ExoPlay$Reconnect`). When a channel that has played stops - an HTTP status from the
  provider's stream server (seen: 402 on every stream of the account at once), a network error, or
  buffering for 6 s after it was playing - the error is no longer passed to the portal or to
  `AutoRecover`. On Fire TV the video turns black as soon as the stream fails (the decoder is released
  before the app is told), so while a channel plays a small copy of the picture is taken every 2 s
  (`PixelCopy` of the video `SurfaceView`, at most 960 px wide, two reused bitmaps); when the stream
  fails, that copy is shown in an `ImageView` right above the video until the new picture is drawn.
  Without a recent copy, one is taken at that moment (at most 0.4 s). An all-black copy is not shown.
  `PlayerView.setKeepContentOnPlayerReset(true)` is also set while a channel plays.
* **Centred bilingual message with the retries** (Romanian first, then English, plain words):
  *Imaginea s-a oprit. Furnizorul a întrerupt transmisia… Reconectez… încercarea 3 din 20 · următoarea
  în 2 s* / *The picture paused. The TV provider briefly interrupted the broadcast… attempt 3 of 20 ·
  next in 2 s*; three causes (provider, connection, stuck); after 2 s of buffering a "waiting for the
  signal" message. Player messages (`DfxFavs.note`, also the empty-stream countdown) are larger and darker, in the middle of the screen.
* **Fresh link right away, then every 3 s for 60 s (20 tries).** favs.js remembers which portal
  request answered with each stream link (`learnLinks` on every answer) and repeats it
  (`DfxFavs.freshLink` → `DfxFav.freshUrl`); the player opens the new link the same way the empty-stream
  retry does (`fp1.i(url)` + `rx0.F()`). Unknown link or no answer in 2.5 s: the same link is reopened.
  Success: *Transmisia a revenit / The broadcast is back*. After 60 s: a final message, the frame is
  released and the error goes to the portal (`onVideoError(code)`), as before fix12. A channel change
  or stop cancels it. Errors before a channel ever played keep the old handling.
* The empty-stream messages (fix11) are bilingual now.
* **Frame rate: no stutter on Android TV boxes, exact rates on Fire TV.** Testers saw stutter with ExoPlayer
  on an Nvidia Shield Pro, a Xiaomi Mi Box S (3rd gen) and a Google TV Streamer 4K set to a fixed 50 Hz
  (the native player didn't stutter): `FrameRate.apply()` forced a display mode through
  `preferredDisplayModeId` and accepted a 24 Hz mode for 23.976 fps (and 60 for 59.94) within 0.12 %.
  Now the mode must match the exact rate within 0.04 % (no mode = display left as it is), on every
  device (`preferredDisplayModeId` plus `Surface.setFrameRate`). ExoPlayer's rate comes first from the frame timestamps (`ExoPlay.Pts`, plugged into
  ExoPlayer's video frame metadata listener: longest steady run of 60+ frames, snapped within 0.03 % to
  23.976/24/25/29.97/30/50/59.94/60), then the stream info, then a frame count (ExoPlayer 2.14.1 as
  bundled by Dinbox).
* Tests: `tests/freshlink-sim.js` 6/6 (other simulations unchanged).

## 2.6.1-fix11 (versionCode 2060122) - 11 Dec 2026
Download: [Dinbox-2.6.1-fix11.apk](https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix11/Dinbox-2.6.1-fix11.apk) · Downloader code **9482754**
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
* **Hold OK = a menu (rule, 9 Dec), any remote** (`favs.js`, `Menus.choose`): in channel Favorites
  Play / Move… / Remove; Move… = Up, Down, To the top, To the bottom, Free move (capture-phase `keydown`/`keyup`:
  38/40 move, 13/23 end, other keys end and pass; the OK `keyup` that picked a line is swallowed for 0.8 s),
  Sort (4 modes). In any other list (channels, films): Play / Add or Remove from favourites (from the item's
  flag). Play = the screen's `key_enter` (else a synthetic OK). Short OK unchanged (plays). Favorites is checked
  before the start screen (on some boxes the user ID stays visible in the lists), for hold OK and Menu.
  Menu and ⏪ ⏩ stay as Fire TV shortcuts. Tip text v4.
  Grid layout (Google TV Streamer, Xiaomi show Favorites as tiles): moving is by channel id (`moveFav`), and
  the highlight is brought back by checking `getSelectedChannel()` after each key (up/down, else left/right,
  else one row and along it), so up/down that jump a whole row no longer move a different channel next time.
  Move mode takes all four arrows (DOM 37–40 and Android 19–22); menu Up/Down = one step, then move mode.
  Test: `tests/remote-sim.js` (32 cases, incl. a 3-column grid).
* **The TV decides, one way** (rule, 10 Dec): after the one-time import, `enforce()` compares the provider's
  favourites (raw `is_favorited` flags of each `channel/list` answer; a paged `video/list favorited_only` 3 s
  after the start-up list) with the TV's and sends the differences (`settings/save` favorite_channel /
  unfavorite_channel, `video/settings/set` is_favorited) through the unwrapped request; changes on the TV are
  sent at once. The provider never changes the TV's list. The favourite profiles of the intermediate betas
  2060116–2060122 were removed: a store with profiles (v2) keeps only "Principal" (`p1`) as the one list (v3);
  `Profiles.java` is gone, the hold-OK window is `Menus.java`; `Dialogs` keeps the update and menu windows from
  overlapping. Test: `tests/sync-sim.js` (12 cases).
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
