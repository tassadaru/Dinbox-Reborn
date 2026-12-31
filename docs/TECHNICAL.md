# Technical notes

All class names below are the obfuscated names in Dinbox 2.6.1 (versionCode 2060100).

## 1. ExoPlayer by default (`patch/0001-exoplayer-default.diff`)

`no1` reads the `activePlayer` preference. Its default comes from `R.string.defaultActivePlayer`
(`native` in the original). If `R.bool.overrideActivePlayer` is true and the app's versionCode is
higher than the stored `activePlayerPrefsOverrideVersion`, the default is written over the saved
preference once.

The patch sets these values:
* `defaultActivePlayer` = `exoplayer`
* `overrideActivePlayer` = `true`

So existing installs are also switched to ExoPlayer on the first start of a new versionCode.

Why it matters: with `native` (android.media.MediaPlayer), Fire OS's `mediaserver` leaks
about 9 MB/min on live streams until the low-memory killer closes Dinbox.

## 2. Auto-reconnect (`patch/0002-autoreconnect.smali.diff`, `patch/AutoRecover.smali`)

How playback works:
* `rx0` queues play requests. `w10` is the ExoPlayer wrapper (`fp1` interface).
* `w10.i(url)` builds a MediaSource (HLS, or progressive with TS flags 9) and prepares the player.
* `w10$b` is the `Player.Listener`. Its `A(e00)` (`onPlayerError`) passes a message string to
  `StbPlayer.G0()`, which forwards it to the web portal as `onVideoErrorWithMessage`.
* There is no native retry. For network-type errors the portal does not recover either, so the
  screen stays black until the user zaps.

Changed methods:

| Method | Change |
|---|---|
| `w10$b.A(e00)` | First calls `AutoRecover.tryRecover(w10, error)`. If that returns true, the method returns without reporting the error. |
| `w10.i(String)` | `AutoRecover.setUrl(url)`. A different URL resets the retry budget. |
| `w10.stop()`, `w10.release()` | `AutoRecover.cancel()`: an intentional stop never reconnects. |
| `StbPlayer.a1()` | Cancels the previous 10 s buffering `Timer` before creating a new one (thread leak). |
| `StbPlayer.e1(int)` | Same for the 120 s retry-reset `Timer`. |

`dinboxfix.AutoRecover.tryRecover`:
1. Returns false when no URL is set, or when the error's cause is `v90$e`
   (`HttpDataSource.InvalidResponseCodeException`). HTTP status errors (such as 402 for an
   expired link) are left to the portal, which fetches a fresh link.
2. Uses a 5-minute window, with at most 8 reconnects in it.
3. Waits `min(1000 << n, 30000)` ms before reconnect n: 2, 4, 8, 16, 30, 30, 30, 30 s.
4. Posts a runnable on the main looper. It calls `w10.i(url)` only if the current URL is still
   the same (the user hasn't zapped or stopped playback in the meantime).
5. Logs with the tag `DinboxFix`.

## 3. Version

versionName `2.6.1-fix2`, versionCode `2060102` (the original is `2060100`).

The higher versionCode means a fix2 install updates over earlier patched builds signed with the
same key. It also triggers the `overrideActivePlayer` migration again.

## Verification done

* androguard bytecode comparison:
  * original → fix2: 38,818 → 38,823 methods.
  * 5 added (AutoRecover), 6 changed (the table above), all others identical.
* Apart from `classes.dex`, `resources.arsc` (2 values) and `AndroidManifest.xml` (version), every
  entry is identical to an apktool round-trip of the original.
* `scripts/build.sh` output vs the released APK: all 1,190 non-signature entries are
  byte-identical.
* Signature schemes v1 (SHA-1 digests, fine for API 17), v2 and v3; zipaligned;
  `resources.arsc` stored uncompressed.

## Observed behaviour (30 Nov 2026)

* **No leaks** over about 2 h on Fire TV Stick 4K 2nd gen, Fire TV Stick 4K Max 2nd gen
  (Fire OS 8.1) and a Toshiba Fire TV (Fire OS 7.7):
  * `mediaserver` was flat at 2–7 MB on all three.
  * Dinbox memory was steady to slightly falling.
* An HTTP 402 on a live stream caused a 9 s black screen, then the portal recovered by itself.
  This is why HTTP status errors are excluded from auto-reconnect.

## 4. fix3: VLC as default player, frame-rate matching (`patch/0003-vlc-framerate.diff`)

Dinbox 2.6.1 contains libVLC 3.0.15 "Vetinari" (`lib/*/libvlc.so`) and a libVLC player class
`zu1`. The `activePlayer` values are `exoplayer`, `libvlc`, `libvlc_mediacodec` and `native`.

`libvlc_mediacodec` makes `zu1` use `:codec=mediacodec_ndk,all`: hardware decoding first, then
every libVLC decoder.

What fix3 changes:

| Change | Where |
|---|---|
| `defaultActivePlayer` = `libvlc_mediacodec` (applied once to existing installs via `overrideActivePlayer`) | `res/values/strings.xml` |
| On the libVLC `Vout` event (0x112), call the new `zu1.dfxMatchFrameRate()` | `zu1.u(MediaPlayer$Event)` |
| `dfxMatchFrameRate()` passes `MediaPlayer.getCurrentVideoTrack()` (`frameRateNum`/`frameRateDen`) to `dinboxfix.FrameRate.apply()` | `zu1` |
| ExoPlayer's `VideoFrameReleaseHelper.setSurfaceFrameRate` becomes a no-op | `bp1.q(Surface, float)` |

`dinboxfix.FrameRate` (source: `patch/FrameRate.java`):
* Ignores frame rates outside 10–125 fps.
* **Android 12+:** `Surface.setFrameRate(fps, FIXED_SOURCE, CHANGE_FRAME_RATE_ALWAYS)`.
* **Android 11:** `Surface.setFrameRate(fps, FIXED_SOURCE)`.
* **Android 6–10:** among display modes with the current resolution, takes those whose refresh rate
  is an exact multiple of the frame rate (within 0.12%; at most 4×). It prefers ≥ 47 Hz, then the
  lowest multiple, and sets the window's `preferredDisplayModeId`.
* **Older:** does nothing.
* Logs with the tag `DinboxFix`.

`FrameRate.java` is compiled against stub classes, converted with dex2jar's `jar2dex`, and
disassembled with apktool into `smali/dinboxfix/FrameRate.smali`.

Verified against fix2 with androguard: 4 methods added, 2 changed, same signing certificate.
Released as v2.6.1-fix3 on 1 Dec 2026, before any device test.

## 5. fix4: reliable frame-rate detection (`patch/0004-framerate-detection.diff`)

Why fix3 didn't switch: for live TS/HLS streams, libVLC's ES info has no frame rate when the video
output starts. The frame rate only arrives later, from the packetizer or decoder. Meanwhile
`org.videolan.libvlc.Media.getTracks()` caches its first result in `mNativeTracks` until the next
parse event, so fix3's single query at the `Vout` event got 0 fps and gave up.

What fix4 does: `zu1.dfxMatchFrameRate()` now calls `dinboxfix.FrameRate.start(SurfaceView, MediaPlayer)`.
That starts a main-thread task at +0.3, 1.0, 2.0, 3.5, 5.5, 8.0 and 12.0 s. Each run:
1. Stops if a newer playback has started (a generation counter) or the player has been released.
2. Clears `Media.mNativeTracks` by reflection and reads `getCurrentVideoTrack()`. If
   `frameRateNum/frameRateDen` is valid, it uses that.
3. Otherwise it measures: `IMedia.getStats().decodedVideo` (or `displayedPictures`) sampled ≥ 2.5 s
   apart. The rate is snapped to the nearest of 23.976, 25, 29.97, 50 and 59.94 if within 6%;
   otherwise it measures again.
4. Applies the rate exactly as in fix3.

Logs (tag `DinboxFix`): `frame rate X fps (stream info|measured)`, `measured X fps over N ms`,
`setFrameRate(X)` or `display mode -> WxH @ R Hz`, and `frame rate unknown`.

Released as v2.6.1-fix4 on 1 Dec 2026, before any device test.

## 6. fix5: audio passthrough (`patch/0005-audio-passthrough.diff`)

libVLC 3.0.15's Android audio output (`android_audiotrack`) has three devices:
* `stereo`: up to 2 channels, compat mode.
* `pcm`: up to 8 channels.
* `encoded:<flags>`: up to 8 channels, with passthrough of AC-3, E-AC-3, DTS, DTS-HD and TrueHD.

How the Java `MediaPlayer` chooses:
* It listens for the HDMI sink's encodings: `AudioDeviceCallback` and
  `AudioDeviceInfo.getEncodings()` on API 23+, `ACTION_HDMI_AUDIO_PLUG` with `EXTRA_ENCODINGS` on
  API 21–22.
* With no encodings reported it uses `stereo`; otherwise `pcm`.
* Only if `setAudioDigitalOutputEnabled(true)` has been called does it use
  `encoded:<flags>` instead.

Dinbox never called it. fix5 adds `zu1.dfxEnablePassthrough(MediaPlayer)`, called in `zu1.n()` right
after the player is created and its event listener set. It calls
`setAudioDigitalOutputEnabled(true)` and logs `audio passthrough enabled: <result>` (tag `DinboxFix`).
The result is `false` if libVLC chose OpenSL ES instead of AudioTrack (a short list of old devices).

Whether a format is passed through depends on what the device reports, which follows its surround
setting:
* Fire TV: *Surround Sound*.
* Android TV / Google TV: *Surround sound* / *Surround sound formats*.

AC-4 (`ENCODING_AC4`) is not among libVLC 3.0.15's passthrough encodings, and libVLC 3.0.15 cannot
decode it.

Verified against fix4 with androguard: 1 method added (`zu1.dfxEnablePassthrough`), 1 changed
(`zu1.n`), same signing certificate.

Released as v2.6.1-fix5 on 1 Dec 2026, before any device test.

## 7. fix6: automatic surround track (`patch/0006-surround-track.diff`)

libVLC selects the first or default audio ES. Dinbox only forwards the track list to its portal
(`zu1.q()` → `StbPlayer` → `gz0.r()`); it never selects one itself.

fix6 adds `dinboxfix.AudioTracks.start(SurfaceView, MediaPlayer)`, called from
`zu1.dfxMatchFrameRate()` (the libVLC `Vout` event) right after `FrameRate.start`. At +1.5, 3, 5
and 8 s it does the following:
1. Stops if a newer playback has started (generation counter) or the player has been released.
2. Clears `Media.mNativeTracks` and collects the `IMedia.AudioTrack` entries: id, codec,
   channels, rate, language.
3. Finds the playing track with `MediaPlayer.getAudioTrack()`.
4. Among tracks with the **same language** (`null`, empty and `und` count as one "unknown"
   language), picks the one with the most channels. At equal channels above 2 it scores
   E-AC-3 > AC-3 > DTS > other.
5. Calls `setAudioTrack(id)` only if that track has more channels than the one playing.

On the first start it also logs every output from `AudioManager.getDevices(GET_DEVICES_OUTPUTS)`,
with type, name, `getEncodings()` and `getChannelCounts()`, plus Fire OS's
`Settings.Global external_surround_sound_enabled`.

Encoding numbers: 5 = AC-3, 6 = E-AC-3, 7 = DTS, 8 = DTS-HD, 14 = TrueHD, 17 = AC-4, 18 = E-AC-3 JOC.

libVLC 3.0.15 in Dinbox has no `display` stream-out module, so playback cannot transcode
(e.g. AAC 5.1 → AC-3). AAC multichannel is decoded to PCM only.

Verified against fix5 with androguard: 11 methods added (AudioTracks), 1 changed
(`zu1.dfxMatchFrameRate`), same signing certificate.

Released as v2.6.1-fix6 on 1 Dec 2026, before any device test.

## 8. fix7: AudioTrack output and display-mode switch (`patch/0007-audiotrack-displaymode.diff`)

Found while testing fix6 on a Fire TV Stick 4K 2nd gen (Fire OS 8, API 30) through adb.

**Audio output.** libVLC's `HWDecoderUtil.getAudioOutputFromDevice()` returns OpenSL ES for any
device whose `Build.BRAND` or `Build.MANUFACTURER` is `Amazon`, and `LibVLC` then adds
`--aout=opensles` unless the option list already contains an `--aout=` entry. OpenSL ES is stereo
only and has no passthrough, so `setAudioDigitalOutputEnabled(true)` (fix5) had no effect on Fire
TV. `dumpsys audio` showed `type:OpenSL ES AudioPlayer`. fix7 adds `--aout=android_audiotrack` to
the options built in `zu1.n()`, right after the `UTF-8` option. `dumpsys audio` now shows
`type:android.media.AudioTrack`. The android_audiotrack module chooses stereo, PCM (up to 8
channels) or `encoded:` passthrough from what the HDMI sink reports. The Amazon rule was most likely
added for A/V sync problems on early Fire TVs; sync is still being checked.

**Frame rate.** Fire OS 8 accepts `Surface.setFrameRate()` but does not change the HDMI mode
(`dumpsys display` stayed at 59.94 Hz). `FrameRate.apply()` now:
1. On API 30+, calls `setFrameRate(fps, FIXED_SOURCE)` (plus `CHANGE_FRAME_RATE_ALWAYS` on API 31+)
   when the surface is valid, then **continues** instead of returning.
2. On API 23+, looks through `Display.getSupportedModes()` for the mode with the current resolution
   whose refresh rate is a multiple (1 to 4) of the frame rate within 0.12%, preferring 47 Hz or
   more, and sets it as the window's `preferredDisplayModeId`.

Tested on Fire OS 8 with a 25 fps live channel: `display mode -> 3840x2160 @ 50.0 Hz`,
`mActiveModeId=5`.

Verified against fix6 with androguard: 2 methods changed (`dinboxfix.FrameRate.apply`, `zu1.n`), same
signing certificate.

Released as v2.6.1-fix7 on 1 Dec 2026.

## 9. fix8: ExoPlayer main, VLC fallback, capability-based audio track (`patch/0008-exoplayer-main-vlc-fallback.diff`)

Why: on HBO 3 and ProTV, VLC 3.0.15 lists extra AAC tracks (no language, 0 channels) in the media
info but does not offer them in its player track list (`getAudioTracks()`), so `setAudioTrack()`
fails and only the stereo tracks can be played. Dinbox has no audio menu with VLC.

New class `dinboxfix.ExoPlay` (source `patch/ExoPlay.java`), hooks:

| Hook | Call |
|---|---|
| `rx0$c.b` (play queue, before `rx0.t()`) | `ExoPlay.onPlay(rx0, url)`: remembers the channel, returns to ExoPlayer after a fallback |
| `w10$b.S(int)` (ExoPlayer state) | `ExoPlay.onState(w10, state)`: on READY, playability check, audio track choice, frame rate |
| `w10$b.A(e00)` (ExoPlayer error, before AutoRecover) | `ExoPlay.onError(w10, e00)`: VLC fallback for `type == 1` (renderer) or a `aw0` (ParserException) cause |
| `rx0$d.c()` ("media not supported") | `ExoPlay.onMediaNotSupported()`: VLC fallback |

Other changes: `no1.d()` always returns `exoplayer`; `res/values/strings.xml` defaultActivePlayer =
`exoplayer`; `rx0.j()` returns 1 (EXTENSION_RENDERER_MODE_ON); `ap1.a(Surface, float, int)` (the
only caller is ExoPlayer's `bp1`, VideoFrameReleaseHelper) no longer calls `Surface.setFrameRate`.
`FrameRate.generation`, `apply()` and a new `snap()` are package-visible for `ExoPlay`.

Fallback: `rx0.B("libvlc_mediacodec")`, then `fp1.i(url)` and `rx0.F()` on the new VLC player
(`rx0.n`, read by reflection). `AutoRecover` is cancelled.

Audio choice (`ExoPlay.Audio` / `chooseAudio`): runs once per `MappedTrackInfo`, waits up to 6 s for
the playing audio `Format` (`wa1.u`) and the channel counts, skips when only one track is playable.
Output capability (`ExoPlay.Caps`): sticky `ACTION_HDMI_AUDIO_PLUG` (encodings, max channels), API 23+
`AudioDeviceInfo` of HDMI / HDMI ARC / eARC / digital-line outputs, and `Settings.Global
encoded_surround_output == 1` (never) -> stereo, no passthrough. Score per track, compared in order:
1. channels reaching the speakers: all of them with passthrough (AC-3, E-AC-3, E-AC-3 JOC, DTS, DTS-HD,
   TrueHD, AC-4 in the sink's encodings), else min(channels, max PCM channels);
2. plays without downmix;
3. passthrough;
4. is the track already playing.

Only tracks with `FORMAT_HANDLED` and the same or no language are candidates. An existing selection
override (Dinbox's menu) is kept. The override disables the other audio renderers so only one plays.

Obfuscated ExoPlayer 2.14.1 names used: `wa1` SimpleExoPlayer (`r()` track selector, fields `t`/`u`
video/audio Format, `F` video DecoderCounters `uq` with `e`/`f`/`g` rendered/skipped/dropped);
`DefaultTrackSelector.g()` MappedTrackInfo `c$a` (`c()` count, `d()` type, `e()` groups, `f()` support),
`v()` Parameters (`r()` builder, `u()` override), `N()` set; builder `d` (`e()` clear, `m()` disable,
`n()` override); `Format` `g` id, `i` language, `r` sampleMimeType, `E` channels, `F` rate, `y` fps;
`e00` ExoPlaybackException (`g` type); `aw0` ParserException.

Java patches that use these classes are compiled against stubs in a placeholder package `dfxroot`
(Java can't import the default package), then `Ldfxroot/` is removed from the smali.

Released as v2.6.1-fix8 on 1 Dec 2026. Device-tested so far: ExoPlayer start, frame rate (4K @ 50 Hz),
single-track channel. The VLC fallback did not trigger in fix8 (see section 10).

## 10. fix9: every HLS audio track, working VLC fallback (`patch/0009-hls-audio-tracks-vlc-fallback-fix.diff`)

**HLS audio tracks.** ExoPlayer 2.14 keeps one audio track per HLS stream:
* the TS reader's PMT parser (`xk1$b`) uses `trackId = (mode == HLS) ? streamType : PID`, and for
  several streams of one type keeps the lowest PID;
* `HlsSampleStreamWrapper` (`j90`) maps the "mappable" types `{audio, video, metadata}` (`j90.d0`)
  by type to one sample queue (`L()`); a second audio track ID gets a dummy output.

New class `dinboxfix.HlsTracks` (source `patch/HlsTracks.java`):
* `tsTrackId(typeId, streamType, pid)`, called in `xk1$b` in the HLS branch: for audio stream types
  (3, 4, 15, 17, 129, 130, 135, 138, 172) the track ID becomes `0x10000 + PID`; other types keep the
  stream type, so video, ID3 and captions are unchanged.
* `track(wrapper, id, type)`, called at the start of `j90.o(id, type)` (`track()`): for audio, returns
  the existing queue with that ID; if the type-mapped audio queue belongs to another ID and the
  wrapper is not yet prepared (`j90.Z`), creates a new queue with `j90.D(id, type)` and restores the
  type mapping (`j90.D` SparseIntArray) to the first audio queue. Otherwise returns null and
  ExoPlayer's own code runs. The first audio track therefore keeps the per-chunk type mapping that
  variant switching relies on (`j90.C` is cleared per chunk).

Each extra queue becomes its own TrackGroup, so Dinbox's audio menu (`w10.C()`, tracks with support 4)
lists all tracks; `ExoPlay`'s automatic choice runs as in fix8 and an explicit menu choice wins.

**VLC fallback trigger.** `rx0.D(url)` is Dinbox's play entry for ExoPlayer and VLC (`rx0$c.b`, the
queue, only feeds the native player). fix8 hooked only `rx0$c.b`, so `ExoPlay.lastRx0/lastUrl` stayed
null and `toVlc()` returned false without logging. fix9 calls `ExoPlay.onPlay(rx0, url)` at the start
of `rx0.D` too.

**Logging.** `ExoPlay.onState` logs every state; on READY every audio/video/text track with MIME,
channels, rate, language and support level (`c$a.f()`, 4 = handled); `onError` logs every ExoPlayer
error with its type.

Tested on a Fire TV Stick 4K (Fire OS 8), Eurosport 4K: HLS, `video/hevc` plus two `audio/mpeg-L2`
tracks (en, ro) with support 1 (no MP2 decoder on Fire TV; the FFmpeg extension doesn't take it
either). With fix8: picture without sound, no audio menu. With fix9: both MP2 tracks exposed
("extra audio track 100de"), "no playable audio track - switching to VLC", VLC plays track 1 (eng),
track 2 (rum) selectable, one active AudioTrack, display 3840x2160 @ 50 Hz.

Released as v2.6.1-fix9 on 1 Dec 2026.

## 11. fix10: aspect ratio for both players, no storage access (`patch/0010-aspect-ratio-no-storage.diff`)

**How Dinbox handled aspect ratio.** The portal calls `_setaspectratio(mode)` -> `rx0.E(mode)` ->
`fp1.b(mode)` on the current player; `_getaspectratio` -> `fp1.c()`; the portal's list comes from
`rx0.k(player)` (each player's `a()`). Problems:
* ExoPlayer (`w10`) offered FIT/ZOOM/FILL/FIXED_HEIGHT/FIXED_WIDTH, VLC (`zu1`) ZOOM/FILL/FIT/16_9/
  FIXED_4_3; unknown names fell back to FILL.
* `rx0.E` never stored the mode in `rx0.o`; the player is recreated per channel and gets `rx0.o`
  (constructor default `RESIZE_MODE_FILL`).
* `zu1` registers `attachViews(this)` as `IVLCVout.OnNewVideoLayoutListener` but `onNewVideoLayout`
  was empty. With a listener, libVLC leaves sizing the surface to the app, so `setAspectRatio` /
  `setScale` had no visible effect (`setVideoScale` needs libVLC's own `VideoHelper`, unused here).
* `zu1.b` changed scale or aspect without resetting the other (zoom = `setScale(2.0)`), and
  `zu1.onSurfacesCreated` forced `setAspectRatio("16:9")`.

**fix10.** New class `dinboxfix.Aspect` (source `patch/Aspect.java`):
* `modes()` = FIT, ZOOM, FILL, 16_9, FIXED_4_3 for `w10$a.a()` and `zu1$a.a()`; `normalize()` maps
  FIXED_WIDTH/FIXED_HEIGHT to FIT; `current()` for `w10.c()` / `zu1.c()`.
* `rx0` constructor: `rx0.o = Aspect.initial()` (saved choice, else FIT); `rx0.E`: `Aspect.choose()`
  stores it in `rx0.o` and SharedPreferences `dinboxfix/aspect_mode_v2`; `rx0.C` (preview window)
  uses FIT instead of FILL.
* Sizing: `rect(pw, ph, videoRatio, mode)` -> the view size inside its container (FIT and forced
  ratios: contain; ZOOM: cover, and x4/3 when the video ratio is within 3% of the container's; FILL:
  match parent), centred (`FrameLayout.LayoutParams.gravity = 17`).
  * ExoPlayer: `w10.b` -> `Aspect.applyExo`; the `AspectRatioFrameLayout` is set to RESIZE_MODE_FILL
    and sized; `AspectRatioFrameLayout.setAspectRatio` -> `Aspect.ratio()` records the video's display
    ratio (incl. pixel aspect) and re-sizes.
  * VLC: `zu1.b` -> `Aspect.applyVlc` (resets VLC's scale and aspect, sizes the SurfaceView);
    `zu1.onNewVideoLayout` -> `Aspect.vlcLayout` (visible size x SAR); `onSurfacesCreated` and the
    video-ready hook re-apply; the VLC window size follows the surface.

**Storage permission.** Dinbox used `READ/WRITE_EXTERNAL_STORAGE` only in `mu` (a device-ID file on
shared storage) and to prompt at start (`StbPlayer.P0`). fix10 removes both permissions from the
manifest (an earlier grant is dropped on update) and sets `bool/disableReadWritePermissionRequest`
to true. `mu.f()` then takes the in-app ID path, the same as on devices where access was denied.

Tested on a Fire TV Stick 4K (Fire OS 8): ExoPlayer live (SD/HD, preview window), VLC live (Eurosport
4K, preview `683x384`, full screen `1920x1080`), VOD 2.40:1 on VLC (Fit `1920x800`, Zoom `2592x1080`,
4:3 `1440x1080`, 16:9 and Fill full screen); login kept; no storage/media permission listed.

Released as v2.6.1-fix10 on 5 Dec 2026.

## 12. fix11: local favourites, hold OK, order, backup, empty stream (`patch/0011-local-favourites.diff`)

**Where favourites live.** The provider's portal (a Microimpuls Smarty template; on the tested Fire TV the
newer "sibseti" design) stores favourites on the server: `settings/save` with `favorite_channel` /
`unfavorite_channel`, `video/settings/set` with `is_favorited`, and `account/channels/update` from the
*edit list* screen. The Favorites category is built in memory from the `is_favorited` flags of the channel
list (`v2/channel/list`), the film Favorites genre is `video/list` with `favorited_only=1`.

**What fix11 does.**
* `dinboxfix.Favs` is added as a second JavaScript interface (`DfxFav`) in `vy1.d`, right after Dinbox's
  own, and `assets/dinboxfix/favs.js` is injected from `StbPlayer$d.onPageFinished`. Storage:
  `shared_prefs/dinboxfix_favourites.xml` (JSON records), `files/dinboxfix_thumbs.bin` (all small images in
  one file: 96×96 logos, 80×120 posters, WebP), `files/dinboxfix_iconhash.txt` (fingerprints of logos seen).
* The script wraps `App.data.request(url, params, cb)`. Favourite writes are answered locally with
  `{"error":0}` (the portal then updates its own lists as usual) and are not sent; for `account/channels/update`
  only the `is_favorited` part is removed and kept, the rest is forwarded. Every answer that carries
  `is_favorited` is rewritten from the local records; `video/list?favorited_only=1` is answered locally.
* Matching after provider changes: ID confirmed by name or logo; else exact name, looser name (quality
  suffixes removed, so SD→HD), then a logo that only one channel uses (same address, or difference hash
  within 6 bits). Only one of name/logo is updated at a time, and only when the other (or the ID) confirms.
  Unmatched favourites stay 90 days as placeholder channels (id ≥ 1900000000, greyed data-URI logo, no URL).
* **Hold OK.** `StbPlayer.dispatchKeyEvent` detects a long DPAD_CENTER and calls `onLongKeyEnter()` in the
  page (`gz0.j`); the script replaces that function: it uses the screen's own favourite function if there is
  one, otherwise the highlighted item from the screen's getter (`getSelectedChannel`, `getSelectedVideo`)
  and the portal's favourite requests. Lists are refreshed with the cursor kept.
* **Order.** The portal's Favorites list is the array returned by
  `App.data.getProgramCategoryChannelList('favorites')`; it is sorted in place after every channel list
  and every change (mode list/name/date/custom stored with the records). Menu, rewind and forward arrive as
  `onAppKeyEvent(82/89/90)`; the script handles them while the Favorites category is shown.
* **Backup.** `dinboxfix.FavsProvider` (authority `tv.dinboxtv.stb.dinboxfix`) serves `/store` and `/thumbs`
  and accepts writes into `files/dinboxfix_restore/`, applied at the next start. It requires
  `android.permission.DUMP`, which only the adb shell holds, so other apps can't read it.
* **Empty stream.** `ExoPlay.onError` recognises an HLS playlist without tags (`aw0`, "could not identify
  any tags"); `ExoPlay.Empty` shows a countdown through the page script and re-opens the same link every
  10 s, at most 6 times, then a timeout message. `w10.i` (new link), `w10.stop` and `w10.release` cancel it;
  playback reaching READY cancels it.
* **Version label.** `Favs.version()` reads versionName/versionCode from the package; the script puts the
  label inside the top-bar element that holds the numeric user ID, so it shows and hides with it.
* Tests: `node tests/favourites-sim.js` runs 25 simulated cases (import, add/remove, reorder, renamed and
  re-added channels, placeholders, SD/HD, 90 days, films, forwarded settings).

## 13. fix11: self-update from GitHub (`patch/0012-self-update.diff`)

**Why.** Every new Dinbox Reborn had to be installed by hand (Downloader code or PC). The app's own
updater (`i6.updateApp(url, version, installWhenDownloaded)`, `ru.dienet.wolfy.tv.androidstb.util.updater`)
only runs when the provider's portal calls it, downloads whatever APK the portal points to, and compares
the version with a fixed `"2.6.1"`, so it can't tell Reborn versions apart and could only ever offer the
official Dinbox (which Android refuses over a build signed with another key).

**What changed.**
* `res/values/bools.xml`: `isAutoupdaterEnabled` = **false**, so `updateApp` answers
  `{error:'update function is not available in this app'}` (the original's own switch).
* `AndroidManifest.xml`: `android.permission.REQUEST_INSTALL_PACKAGES` (needed to open an install
  session on Android 8+; the user still allows *Install unknown apps* for Dinbox once and confirms
  each install).
* `dinboxfix.Updater` (started from `Favs.inject`, i.e. when the portal page has loaded):
  * **Start-up order.** `Updater.start` runs from `Favs.attach` (the portal WebView exists, the page is not
    loaded yet), so the update check is the first network call. `favs.js` holds the portal's first
    `channel/list` request until `DfxFav.updateState()` says `done` (at most 8 s), then sends it; on its
    answer `checkChannelList` compares it with the list saved at the last start (`S.snap`: id + name):
    new, gone, renamed, entries without id/name, duplicate ids; then the favourites are matched, synced,
    ordered and the lists refreshed. Log lines `startup 1/3`, `2/3`, `3/3`; a centered message when
    favourites were followed (moved/renamed), came back or became unavailable.
  * At start and every 12 h: `GET https://api.github.com/repos/tassadaru/Dinbox-Reborn/releases/latest`
    (User-Agent `DinboxReborn-Updater`, nothing else sent). Drafts and pre-releases are ignored.
  * The release text ends with an HTML comment `<!-- dinbox-reborn-update versionCode=N sha256=H -->`
    (added by `scripts/release-notes.py`, so it is there after `Update-Release-Notes`). If the text has
    no marker yet, the release counts only when its tag has a higher `fixN` than the installed
    versionName, with the SHA-256 from the asset's GitHub `digest`. No SHA-256, no offer.
  * Newer: `Favs.updateTick()` (called by the start-screen version label in `favs.js` every 0.7 s)
    returns *Actualizare disponibilă: fixN*, appended to the label, and once per app start posts an
    `AlertDialog` (dark device theme) with **Actualizează / Update**, **Mai târziu / Later**,
    **Sari peste / Skip** (stored in prefs `dinboxfix_update`, key `skip` = versionCode).
  * Update: if `canRequestPackageInstalls()` is false, a second dialog explains *Settings > My Fire TV >
    Developer Options > Install unknown apps* and can open `MANAGE_UNKNOWN_APP_SOURCES`. Then
    `PackageInstaller` session (MODE_FULL_INSTALL, `setAppPackageName`, `setSize`), the APK streamed
    from `browser_download_url` straight into `openWrite("base.apk")` while hashing (no file in
    storage; needs about twice the APK size free), SHA-256 compared, `commit()` with a
    PendingIntent to a runtime receiver; `STATUS_PENDING_USER_ACTION` starts Fire OS's install screen,
    the other statuses show a centered message. Progress shows in the centered page message
    (`Favs.note`).
  * Turning on *Install unknown apps* makes Fire OS kill the app ("REQUEST_INSTALL_PACKAGES changed").
    So the verified session id is saved (prefs `sid`, `scode`, `sname`) before `commit()`; 6 s after the
    next start `resumeSaved()` commits it again, or, if Fire OS already has it, starts
    `android.content.pm.action.CONFIRM_INSTALL` with `EXTRA_SESSION_ID` for it: the install screen comes
    back without a new download. The session is abandoned once the installed versionCode reaches it.
    If the user went to the settings before downloading (prefs `go`), the next start downloads
    without asking again.
  * Same package and signing key, so the update keeps the login, settings and favourites.
* Log: `adb logcat -s DinboxFix | grep update:`.

## 14. fix11: the TV decides, the provider follows (`patch/0012-self-update.diff`)

Rule (10 Dec 2026): after the one-time import of the provider's favourites, the TV's list is the truth.
* **Store v3** (`favs.js`, prefs `dinboxfix_favourites` / `store`): `{v:3, imported, ch, vod, order, sync,
  snap, hints}`, one list. Stores from the intermediate profile betas (v2, 2060116–2060120) keep only the
  main profile `p1` ("Principal") and record `migratedFromProfiles`; v1 stores are taken as they are.
* **One way, TV -> provider:** `enforce(kind, prov, local, inScope)` sends every difference: favourites on the
  TV missing on the provider are added there, favourites on the provider not on the TV are removed there.
  Channels: `prov` = the raw `is_favorited` flags of each `channel/list` answer (read before they are
  replaced), only ids present in the list count. Films: a paged `video/list?favorited_only=1` 3 s after the
  start-up list. A change on the TV (hold OK, edit list) is sent at once. Sending: `settings/save
  {favorite_channel|unfavorite_channel: id}` and `video/settings/set {vid, is_favorited}` (same URL and value
  type the portal used), one at a time through the unwrapped request; a refusal or no answer in 15 s stops
  the queue until the next channel list. `S.sync` records what the provider had. Nothing the provider has is
  ever copied to the TV after the import.
* Logs: `provider ch|vod: N added and M removed there to match the TV` / `matches the TV`,
  `sync: channel N added to / removed from the provider`.

## 15. fix11: hold OK = a menu, with any remote

The Xiaomi Mi Box S (3rd gen) and Google TV Streamer remotes have no Menu, ⏪ or ⏩ (their app/★/TV+ buttons
are taken by the system). Rule (9 Dec 2026): a short OK always plays; holding OK opens a menu.
* **Channel Favorites** (`onLongKeyEnter`, checked first): **Play**, **Move…**, **Remove**. Move… =
  **Up / Down** (`moveFavourite`), **To the top / To the bottom** (`moveFavouriteTo`, the cursor follows),
  **Free move** (capture-phase `keydown`/`keyup` on `window`: ▲ 38 / ▼ 40 move, OK 13/23 ends, Back or any
  other key ends and works as usual, leaving Favorites or 2 min idle ends; the message stays on screen), **Sort**
  (the 4 orders, current one ticked). Moving switches to the custom order.
* **Any other list** (channels, films): **Play** and **Add to favourites** or **Remove from favourites**,
  chosen from the item's (local) `is_favorited`. Add/Remove is the same toggle as before.
* **List or grid:** on Fire TV Favorites is a vertical list; on the Google TV Streamer and Xiaomi Mi Box it is
  a grid of tiles, where up/down jump a whole row. Moves are done by channel id (`moveFav(sc, id, how)`, how =
  ±1 / top / bottom); then `follow()` puts the highlight back on that id, checking `getSelectedChannel()` after
  each key: up/down, else left/right (undoing a wrong key), else one row and along it; `followFar()` for
  top/bottom. Move mode remembers the id, so even if the highlight can't follow, the next arrow moves the same
  channel. All four arrows (37–40, Android 19–22): ◀ ▲ earlier, ▶ ▼ later. Menu Up/Down = one step, then move mode.
* **Play** = the screen's own OK handler (`key_enter`, else `key_ok`/`key_center`/`enter`, else a synthetic
  OK key event).
* Windows: `DfxFav.choose(title, items, key)` → `Menus.choose` (native list, through `Dialogs`) →
  `DfxFavs.onChoice(key, i)`; the OK `keyup` that picked a line is swallowed for 0.8 s.
* Favorites is checked first, for hold OK and Menu, because on some boxes (Xiaomi Mi Box S) the user ID that
  marks the start screen stays visible in the channel lists.
* Menu and ⏪ ⏩ keep working on Fire TV remotes.

## 16. fix12: frozen picture, message, fresh link every 3 s (`patch/0013-frozen-stream-reconnect.diff`)

**The problem.** On 13 Dec two TVs on the same account went black at the same second: the provider's
stream server answered **HTTP 402** for every playing link. `AutoRecover` (fix2) leaves HTTP-status
errors to the portal, which reported the error, waited about 5.5 s, fetched a new link and started it;
on one TV the first new link got another 402 and the portal waited 10 s more. Black for 9 s and 20 s.

**What fix12 does** (`ExoPlay$Reconnect`, hooks unchanged: `w10$b.S` → `onState`, `w10$b.A` → `onError`,
`rx0$c.b` → `onPlay`, `w10.stop/release` → `onStopped`):

1. **Only for a channel that has played** (`sawReady`, set at ExoPlayer state 3 and cleared when the
   portal starts a channel). A channel that never started keeps the old handling (`AutoRecover`,
   then the portal).
2. **Triggers.** `onError` with no format problem (`formatProblem() == null`, so not a VLC case):
   an HTTP status (`v90$e`, code in field `i`) = *provider*, anything else = *connection*. Or state
   3 → 2 (buffering) that lasts 6 s = *stuck*; after 2 s of such buffering a "waiting for the
   signal" message (cleared at state 3).
3. **Frozen picture.** Tested 14 Dec: on Fire TV the video is already black when `onError` arrives
   (ExoPlayer releases the decoder before notifying), so `setKeepContentOnPlayerReset(true)` alone is not
   enough. `FRAME` keeps a small copy of the video `SurfaceView` with `PixelCopy` (API 24+, at most 960 px
   wide, two reused bitmaps: about 4 MB); since build 2060128 `dinboxfix.FrameCopy` decides when:
   every 2 s while a channel plays (state 3) only if the video (Media3 `Player.getVideoSize`, read from
   `M3Player.x`) is at most 1920x1088 and each copy takes at most 300 ms (one slower copy stops the regular
   copies until the app restarts), plus one copy when a playing channel starts buffering (state 3 → 2,
   unless the last copy is under 2.5 s old). Reason: on a Toshiba Fire TV (AFTBOXE1, MediaTek/MStar) the
   copy goes through the TV's video chip and held 4K video for about a second; Media3 then dropped to the
   next keyframe and flushed the decoder after every copy (a big stutter every 2 s). HD was not affected.
   Log: `frame copy: ...`. When a cycle starts, the
   last copy (if under 10 s old and not all black) is shown in an `ImageView` added right above the
   video surface in its parent, scaled to it; without one, a copy is attempted then (at most 0.4 s
   before the first try). The copy is removed 0.6 s after the stream plays again, at once on a channel
   change, a stop or after giving up. `setKeepContentOnPlayerReset(true)` is still set at state 3
   (false when the portal starts another channel), so the shutter doesn't close either.
4. **Retries.** Try 1 at once, then every 3 s; at most 60 s (20 tries). Each try asks the page for a
   fresh link: `DfxFavs.freshLink(url, token)` in favs.js repeats the portal request whose answer
   contained that link (`learnLinks()` records, for every answer of `App.data.request`, each `http(s)`
   string that is not an image, with the request URL, its parameters and the key path; arrays with
   more than 50 items are skipped) and answers `DfxFav.freshUrl(token, link)`. No known request, no
   link in the answer, or no answer in 2.5 s: the same link is reopened. The link is opened as in the
   empty-stream retry: `fp1.i(url)` then `rx0.F()`, with `busy` set so our own `w10.stop` does not
   cancel the cycle. Errors of a try are swallowed (no portal report); the next try waits for its
   3-second slot.
5. **Message** (`Favs.note`, in the middle of the screen, larger and darker for player messages, updated every second):
   Romanian first, then English, in plain words, with the cause and *attempt n of 20 · next in s*.
   Success (state 3): *Transmisia a revenit. / The broadcast is back.* for 2.5 s. After 60 s:
   *Nu am putut relua transmisia timp de un minut… / The broadcast could not be resumed for a
   minute…* for 10 s, the frame is released and `onVideoError(code)` is called in the page so the
   portal takes over as before.
6. **Cancel:** the portal starts a channel (`onPlay`), playback is stopped by the portal (`onStopped`
   when not `busy`), or a format problem sends the channel to VLC.
7. Log lines start with `reconnect:` (tag `DinboxFix`), and favs.js logs `fresh link from <path>` or
   `fresh link: no request known for this stream`.

**Frame rate (fix12).** Stutter reported with ExoPlayer (2.14.1, bundled by Dinbox) on an Nvidia Shield Pro,
a Xiaomi Mi Box S 3rd gen and a Google TV Streamer 4K running a fixed 50 Hz; the native player was smooth.
`FrameRate.apply()` now:
- calls `Surface.setFrameRate(fps, FIXED_SOURCE, CHANGE_FRAME_RATE_ALWAYS)` on Android 11+ as before (the
  device's own "match content frame rate" setting decides what happens);
- sets `preferredDisplayModeId` on every device (Fire OS and Android TV boxes);
- accepts a display mode only if its refresh is an exact multiple within 0.04 % (was 0.12 %, which let 24 Hz
  stand in for 23.976 and 60 Hz for 59.94).

ExoPlayer path (`ExoPlay.Fps`): first `ExoPlay.Pts` replaces the app-level slot `g` of ExoPlayer's frame
metadata listener (`wa1.g`, class `wa1$d`, interface `zo1.d(presentationTimeUs, releaseTimeNs, Format,
MediaFormat)`, sent to the video renderer as message 6), records up to 240 frame timestamps and computes
the rate over the longest steady run of 60+ frames (no gap, jump or repeat: each step within 0.5–1.5× the
median); `FrameRate.snapExact` maps it within 0.03 % to 23.976/24/25/29.97/30/50/59.94/60. Waits up to 8 s;
then falls back to the stream info (`Format.frameRate`) and the frame-count measurement as before. The
listener is removed afterwards and the previous one kept. Log: `frame rate X fps from the frame timestamps`.

## 17. fix12: Media3 1.11.1 as the main player (`dinboxfix.M3Player`, `patch/media3/`)

**Why.** Dinbox ships ExoPlayer 2.14.1 (June 2021), obfuscated inside the app, so it can't be swapped in place.
Media3 (the current ExoPlayer) is added next to it as `classes2.dex`; the old one stays for older devices.

**Build** (`scripts/build-media3.sh`, output `patch/media3/classes2.dex`; `scripts/build.sh` step 3b turns it
into `smali_classes2`): GitHub sources of androidx/media 1.11.1 + Guava 33.3.1 (Google's Maven isn't
reachable from the build environment), `javac --release 8 -implicit:class` from `patch/M3Player.java`
(about 2 700 classes), ProGuard 7.6.1 `-target 7` (lambdas, default/static interface methods; ART has no
LambdaMetafactory), `tools/Strip.java` (drops class-retention annotations; `Comparator.comparing`,
`Function.identity`, `Collector.of` → `dinboxfix.J8`), dx `--min-sdk-version=21` → dex 035, about 3.7 MB.
Source changes (`media3-1.11.1-dinbox.diff`): TsExtractor in HLS mode gives each audio PID its own track ID
(stream types 3, 4, 15, 17, 129, 130, 135, 138, 172), HlsSampleStreamWrapper maps only the first audio
stream and gives every further one its own sample queue (all languages in the menu, as fix9 did for
2.14); `C.SUGGESTED_MAX_IPC_SIZE` constant; `String.stripTrailing`/`Thread.threadId` replaced.

**Hook.** `rx0.B("exoplayer")` calls `ExoPlay.newExo(playerView, stateListener, hwAccel, mixedMime,
shutterListener, new rx0$d())` first: on Android 8+ it creates `dinboxfix.M3Player` by reflection; null →
Dinbox's `w10` as before. `ExoPlay.keepPlayer()` replaces `instance-of w10` so the Media3 player is kept.

**M3Player** (implements `fp1`; a track counts as playable with `isTrackSupported(i, true)`, i.e. also when it
exceeds the decoder's declared limits, as the track selector allows: some films report 90000 fps): `setPlayer(null)` + `setKeepContentOnPlayerReset(true)` on Dinbox's
PlayerView, Media3 renders into its `SurfaceView`; the `exo_shutter` view is shown at a new channel and hidden
at the first frame (not during a reconnect). Track selector: exceed renderer capabilities, no tunnelling,
non-seamless adaptiveness, mixed-MIME adaptiveness from Dinbox's resource; renderers with decoder fallback;
`VIDEO_CHANGE_FRAME_RATE_STRATEGY_OFF`. Links: `file:///` progressive, `.m3u8` HLS (chunkless), other
progressive TS (`setTsExtractorFlags(9)`); HTTP via DefaultHttpDataSource (cross-protocol redirects, no
user agent, as Dinbox). Events → Dinbox state codes (1, 2, 3, 5; 3/4 for paused/playing), audio and
subtitle lists with ExoPlayer's track-name strings from Dinbox's resources, `f(i)`/`j(i)` as
TrackSelectionOverride. Video size → `AspectRatioFrameLayout.setAspectRatio` (→ `Aspect.ratio`). Errors:
"could not identify any tags" → empty-stream countdown; HTTP status → `ExoPlay.Reconnect` (code); 3xxx–5xxx
(parsing, decoding, audio) or no playable audio/video track → VLC; `BEHIND_LIVE_WINDOW` → seek to live and
prepare; otherwise Reconnect, then the portal. Exact frame rate: Media3 `VideoFrameMetadataListener`, same
steady-run method as `ExoPlay.Pts`, fallback to `Format.frameRate` after 8 s → `FrameRate.apply`. Audio:
same scoring as ExoPlayer 2.14 path (`ExoPlay.Caps`) unless a track was picked in the menu.
Logs: `player: Media3 (ExoPlayer 1.11.1)`, `Media3 state N`, `Media3 error CODE (NAME)`.

## 18. fix12: libVLC 3.7.8 (VLC 3.0.25) (`patch/libvlc/`, build step 3c)

Dinbox 2.6.1 ships libVLC 3.0.15 (a slightly customised build). fix12 replaces it with VideoLAN's official
`org.videolan.android:libvlc-all` 3.7.8 (Maven Central, SHA-256 checked by `scripts/build.sh`):

* native: `libvlc.so`, `libvlcjni.so`, `libc++_shared.so` for arm64-v8a and armeabi-v7a (the JNI library and
  the Java classes must come from the same package); `assets/lua`, `assets/hrtfs`. `lib/x86*` are removed.
  The newer libc++ also serves ExoPlayer's `libffmpegJNI.so` (same `__ndk1` ABI).
* Java: the package's `classes.jar` (Java 11 bytecode) → ProGuard 7.6.1 `-target 7` → `Strip` → dx
  `--min-sdk-version=21` = `patch/libvlc/libvlc-3.7.8.dex` (`scripts/build-libvlc.sh`, reproducible byte for byte);
  step 3c replaces `smali/org/videolan` with it. No Kotlin/AndroidX references in it.
* Compatibility: all 63 libVLC members referenced by `zu1` and `dinboxfix` (incl. `mNativeTracks`,
  `getVLCVout`, `IVLCVout.setWindowSize` used by reflection) exist with the same signatures; the three listener
  interfaces `zu1` implements are unchanged. Only `MediaPlayer(ILibVLC, String)` is gone →
  `dinboxfix.VlcCompat.newPlayer()` (+ `media()` before `setMedia`, deinterlace as media options).
  `org/videolan/R$id|layout|color|string` (`patch/libvlc/R/`) give libVLC's resource names Dinbox's existing ids.
* Java 11 nest access: libVLC's inner classes use each other's private members directly (allowed by the JVM since
  Java 11, refused by ART with `IllegalAccessError`). `patch/libvlc/tools/NestFix.java` (run by
  `scripts/build-libvlc.sh` after ProGuard) makes every private member used from another class package-private
  and turns `invokespecial` calls to such methods into `invokevirtual`; 18 fields and 30 methods in 3.7.8.
* libVLC 4.0 (`4.0.0-eap*`) is an early-access preview with a new track API (`getTracks`/`selectTrack`,
  no `TrackDescription`, no `getCurrentVideoTrack`); it is not in fix12. The work for it is on branch `vlc4`:
  adapter `dinboxfix.Vlc4` (libVLC 3 track calls → libVLC 4 track API, string track IDs ↔ stable numbers,
  -1 = off), `scripts/vlc4-rewrite.py` (build step 3d) and a 4.0.0-eap29 test build. VLC stays the fallback
  player; it moves to libVLC 4 once VideoLAN publishes a stable 4.0.

## 19. fix13: hidden interruptions (`patch/0014-hidden-interruptions.diff`)

Sources: `patch/Fix13.java`, `patch/ListBridge.java`, `patch/Load.java`, `patch/Sessions.java`, the "fix13" block in `patch/favs.js`.
The patch is applied after build step 3b, because most of it lives in `smali_classes2` next to Media3. The small hooks in existing classes
(`M3Player`, `M3Player$Listener`, `ExoPlay$Reconnect`, `FrameRate`, `Favs`, `rx0`, Media3's `HlsSampleStreamWrapper`) are in the patch only; `patch/M3Player.java`
and `media3-1.11.1-dinbox.diff` still match `patch/media3/classes2.dex`, which is unchanged since fix12.

* **`Fix13.hls`** builds the media source for every HLS address. `Link` = the channel that plays; `Src` = a `DataSource` that sees every list request. Lists of a live channel that has
  played are read whole and pass through `ListBridge.apply`; pieces go straight through. Two HTTP settings: 5 s / 6 s for a running live channel, 8 s / 10 s for everything else.
* **Refusal** (`Src.open`): one fresh link from the page (`DfxFavs.freshLink`, answered through `DfxFav.freshUrl`); if its list is refused too, `DfxFavs.twinLink` gives the SD twin's link. `stoodIn` serves the
  twin's list, asks HD again every `REST_MS` and hands the player back. `Patience` (`LoadErrorHandlingPolicy`) keeps Media3 asking once a second instead of failing.
* **`ListBridge`** keeps its own window of 6 pieces. State: last piece handed on (number, end in programme time) and its source. A new source starts at the first piece that is less than half
  over at the player's end time; without usable times, at its newest 3 pieces. Every seam gets `EXT-X-DISCONTINUITY`; marks that leave the window are counted in `EXT-X-DISCONTINUITY-SEQUENCE`.
* **`HlsSampleStreamWrapper.dinboxAudio`**: after a discontinuity Media3 makes a new extractor. An audio stream first looks for the queue that already has its ID, then takes the next audio queue nobody feeds yet; extra ones are
  discarded. Before, the first audio stream seen took the type-mapped queue, which could be another language's.
* **Reserve** (`Fix13.reserve`, once a second): lowest `getTotalBufferedDuration` of the last 8 s against the goal (`full()`); speed through `setPlaybackParameters`. 0.97 for sport and pictures above 1088 lines, 0.99 for the rest, 1.03 for sport on the way back.
  `Load` (a `DefaultLoadControl`) allows 90 s for live windows. Growth ends when 5 minutes bring less than 1 s, or the memory is full.
* **`Sessions`**: every opening of a channel is a possible session start; the next possible end is start + 2 h. A real refusal clears the list. Used for sport only.
* **Watcher** (favs.js `hdDown`, `qualityTick`): real channel changes through the portal's player screen, so number, name and guide always match what plays.
* **Last picture**: `Fix13.over` puts an `ImageView` above every video view and below the page, exactly over the video. Used for the frozen picture and for channel changes (removed 80 ms after the new first frame, at the latest after 8 s).
* **Display mode**: the last mode is requested when the page attaches (`Fix13.start`), and a known channel's rate when its link opens.
* **Preferences** (`dinbox_fix13`): last mode, frame rate per channel (hashed address without its token), possible session starts. No links, names or account data.

Log (`adb logcat -s DinboxFix`): `silent: ...` (refusals and seams), `reserve: ...`, `stuck: ...`, `quality: ...`, `switch: ...`. Links are never logged.

Tests: `node tests/fix13-sim.js`; `javac -d /tmp/t patch/ListBridge.java patch/Sessions.java tests/ListBridgeTest.java tests/SessionsTest.java`, then `java -cp /tmp/t dinboxfix.ListBridgeTest` and `java -cp /tmp/t dinboxfix.SessionsTest`.

## 20. fix14: the same moment in another channel, audio per channel (`patch/0015-same-moment-audio-memory.diff`)

Sources: `patch/Fix13.java`, `ListBridge.java`, `Seam.java`, `Grow.java`, `AudioMemory.java`, `AudioTee.java`, the "fix14" parts of `patch/favs.js`. Applied last (build step 3e). The only change to
Media3 is in `HlsSampleStreamWrapper`: three hooks for `AudioTee` (`track`, `endTracks`, `onNewExtractor`), in the patch only.

* **`Seam`** (pure Java): reads the transport stream (PES times, ADTS frames, H.264/HEVC keys), and matches two pieces of mono sound at 4 kHz with an FFT; the answer is the offset and the likeness.
* **`Fix13.look`** loads the newest pieces of the stand-in while the channel plays, decodes the first seconds of AAC with `MediaCodec`, and keeps the difference of the two clocks (`ListBridge.exact`) and how late the
  stand-in is (`Link.late`). `listen` does the same at a cut if it isn't known yet (3-5 s of work while the reserve plays).
* **`ListBridge`** starts the other source at the piece that holds the player's end moment; `#dfxcut=<ms>` on its address makes `Src` leave out everything before the nearest picture key.
* **`Src.visit`**: without a stand-in, an SD channel that is not PIN-locked is opened and a few of its pieces are read and thrown away; after `QUIET_MS` the refused channel is asked with a fresh link only.
* **`Link.frozen` / `Src.thaw` / `Src.slow` / `ListBridge.gone`**: lists that stand still, pieces that hang, pieces that are gone.
* **`AudioTee`**: a `TrackOutput` that writes one track to several queues; it ends as soon as a second audio track appears.
* **`AudioMemory`**: one line per channel: language, place, number of tracks, `u` (picked) or `a` (automatic). The portal's automatic choice never replaces a pick.
* **`Grow`**: rewrites a finished recording list as an open one while the programme is on air, reads it again and adds what is new, joined by the pieces' times.
* **favs.js**: `hdMatch`/`epgTick` (guide of the 4K channel and the HD channels of its brand), `otherLink`, `hookPause`/`fromNow`/`recTick` (pause, resume, rewind), `fromStart`/`playerLines` (menu), `hookAudio`.

Tests: `node tests/fix14-sim.js`; `SeamTest`, `GrowTest`, `AudioMemoryTest`, `ListBridgeTest` like the ones in §19. `AudioTeeTest` needs Media3 and the Android classes on the class path.
