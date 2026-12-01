# Release notes (ready to paste into each GitHub release)

One block per release, newest first. When a new version comes out, add a block at the top; the
older blocks stay as they are, so every release keeps its own description.

---

## v2.6.1-fix8

**ExoPlayer first, VLC as automatic fallback, best audio track for your speakers.**

* ExoPlayer is the main player; a channel ExoPlayer can't play switches to VLC by itself.
* Picks the audio track with the most channels your TV / soundbar / receiver can actually play
  (stereo with TV speakers). Never changes the language; your own pick in Dinbox's menu wins.
* Dolby passthrough with ExoPlayer; frame-rate matching (50 Hz for European channels) with both players.
* Installs over any earlier Dinbox Reborn and keeps the login. New and still being tested:
  if it gives you trouble, uninstall it and install fix2.

New to this? **[Step-by-step install guide](https://github.com/tassadaru/Dinbox-Reborn/blob/main/installer/README.md)**.
Downloader link: `https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix8/Dinbox-2.6.1-fix8.apk`
SHA-256: `7e8d22f916e4508449468165bf88c041545ac9b1c1d4799bc40da68ac5b928b6`

---

## v2.6.1-fix7

**Frame-rate switch and surround sound that work on Fire TV (VLC).**

* Fire OS 8 ignored the refresh-rate hint; fix7 asks for the matching display mode directly
  (tested: 25 fps channel -> 4K at 50 Hz).
* VLC sent stereo only on Amazon devices; fix7 uses Android's normal audio output, so Dolby
  passthrough and 5.1 reach the soundbar.

Downloader link: `https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix7/Dinbox-2.6.1-fix7.apk`
SHA-256: `cebd9446f83f6b596a5c8c83a2b3f5744531bddc92510f0a34e303096f68b715`

---

## v2.6.1-fix6

**Plays the 5.1 track automatically (VLC)** when a channel has a stereo and a 5.1 track in the
same language. Superseded by fix7 (on Fire TV the sound was still stereo only).

Downloader link: `https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix6/Dinbox-2.6.1-fix6.apk`
SHA-256: `eca08f06b3fcb038d7bc68f8a10c60cf99549311b409b6fb1c66f72922cd855d`

---

## v2.6.1-fix5

**Surround sound passthrough (VLC):** Dolby Digital, Dolby Digital Plus (incl. Atmos), DTS,
DTS-HD and TrueHD go untouched to the TV / soundbar / receiver. On Fire TV effective from fix7.

Downloader link: `https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix5/Dinbox-2.6.1-fix5.apk`
SHA-256: `73aece11ebd1d6fecac356f84be325e57e5f458afc9ee636227c07b75b4b9005`

---

## v2.6.1-fix4

**Frame-rate matching that works on live channels (VLC):** retries until the stream's frame rate
is known, or measures it. Fixes fix3 leaving the TV at 60 Hz.

Downloader link: `https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix4/Dinbox-2.6.1-fix4.apk`
SHA-256: `155902846cb2393db73e72f43a27cbaaa24adcd823e8bc95b409ebfa99cf3a88`

---

## v2.6.1-fix3 (superseded)

**VLC as default player and frame-rate matching.** Superseded by fix4: the switch did not work on
live channels.

Downloader link: `https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix3/Dinbox-2.6.1-fix3.apk`
SHA-256: `54ccbbbf68b2160cd4dab10124e0b1d570825ef5f8ce62d38ca1f4a1847a5958`

---

## v2.6.1-fix2 (long-tested fallback)

**Memory-leak fix (ExoPlayer) and auto-reconnect:** the picture comes back by itself after a
network hiccup instead of staying black. No frame-rate matching, no passthrough.

Downloader link: `https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix2/Dinbox-2.6.1-fix2.apk`
SHA-256: `91617b2cae0b304fc2d6230dd5d09b78fcbebbab1c9349427c60d78a1e94fab7`
