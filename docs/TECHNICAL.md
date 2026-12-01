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
