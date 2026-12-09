**Dinbox Reborn 2.6.1-fix9: Toate pistele audio în meniu, sunet pe Eurosport 4K** · versionCode 2060109 · 1 dec. 2026 · stare: înlocuită de fix10 (formatul imaginii nu funcționa)

## Cod Downloader / Downloader code: **8127283**

**Limba / Language:** [Română](#ro) · [English](#en)

<a name="ro"></a>

## Română

> Există o versiune mai nouă: **[cea mai nouă versiune](https://github.com/tassadaru/Dinbox-Reborn/releases/latest)**. Această pagină rămâne, ca toate versiunile să poată fi descărcate în continuare.

Pe un Fire TV / Fire Stick sau Google TV / Android TV: deschide aplicația **Downloader**, tastează **8127283** și apasă **Go**, apoi **Install**.

### Nou în fix9
* **Meniul de sunet are din nou toate pistele audio.** Pe canalele HLS, ExoPlayer păstra o singură pistă audio pe format, așa că meniul nu avea din ce alege. Acum toate pistele sunt acolo; alegerea automată a celei mai bune rămâne și poți alege oricând alta.
* **Sunet pe Eurosport 4K** (audio MP2, pe care ExoPlayer nu îl poate decoda pe Fire TV): trecerea automată la VLC din fix8 nu se declanșa; acum se declanșează. Testat: Eurosport 4K rulează cu sunet prin VLC (engleză, româna se poate alege) la 4K 50 Hz.
* Jurnalul arată fiecare pistă, starea playerului și fiecare eroare: `adb logcat -s DinboxFix`.
* Problemă cunoscută: opțiunile de format al imaginii nu funcționau corect cu niciun player (rezolvat în fix10).

### Include și (tot ce au versiunile anterioare)
* fix8: **Întâi ExoPlayer, VLC ca rezervă automată**, și pista audio cu cele mai multe canale pe care difuzoarele tale le pot reda efectiv.
* fix7: **Funcționează pe Fire TV / Fire OS 8:** televizorul chiar schimbă rata de reîmprospătare (modul de afișare), iar Dolby / 5.1 chiar ajung la soundbar (VLC folosea o ieșire doar stereo pe dispozitivele Amazon).
* fix6: **Pista 5.1 aleasă automat** când un canal are și o pistă stereo în aceeași limbă.
* fix5: **Surround passthrough:** Dolby Digital, Dolby Digital Plus (Atmos), DTS, DTS-HD și TrueHD ajung neatinse la televizor / soundbar / receiver.
* fix4: **Potrivirea ratei de cadre funcționează pe canalele live:** întreabă din nou până se cunoaște rata de cadre a fluxului sau o măsoară.
* fix3: **Playerul VLC și potrivirea ratei de cadre:** televizorul urmează canalul (25/50 fps -> 50 Hz, NTSC -> 59,94 Hz, film -> 24 Hz); gata cu 23,976 Hz pe canalele PAL.
* fix2: **Reconectare automată:** după o întrerupere a rețelei imaginea revine singură, în loc să rămână neagră; rezolvată pierderea de fire de execuție la încărcare.
* fix1: **Rezolvarea scurgerii de memorie:** ExoPlayer în locul playerului încorporat în Android, care făcea ca `mediaserver` din Fire OS să crească ~9 MB/min până când Dinbox era oprit forțat.

### Instalare
* **E prima dată?** Urmează [ghidul pas cu pas pentru începători](https://github.com/tassadaru/Dinbox-Reborn/blob/main/installer/README.md) (Fire TV, Google TV / Android TV / Nvidia Shield sau un PC cu Windows).
* Pe televizor, în aplicația **Downloader**, tastează codul **8127283** și apasă **Go**. Sau tastează adresa completă:
  ```
  https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix9/Dinbox-2.6.1-fix9.apk
  ```
* Se instalează peste orice Dinbox Reborn mai vechi și păstrează autentificarea. Dacă vii de la Dinbox oficial: dezinstalează-l întâi (te autentifici din nou). Revenirea la o versiune mai veche: dezinstalează întâi.
* Activează pe televizor setările *Match frame rate* și *Surround sound*: vezi [tabelul de setări](https://github.com/tassadaru/Dinbox-Reborn/blob/main/README.md#setari).

SHA-256 pentru `Dinbox-2.6.1-fix9.apk`: `9d283faf40cfa3aeb3d79d83694b40f7fd482602cc9fa6483ab77277d0b1a3fc`

Istoricul complet: [Istoricul versiunilor](https://github.com/tassadaru/Dinbox-Reborn/blob/main/README.md#istoric)

---

<a name="en"></a>

## English

> A newer version is available: **[latest release](https://github.com/tassadaru/Dinbox-Reborn/releases/latest)**. This page is kept so every version stays downloadable.

**Dinbox Reborn 2.6.1-fix9: All audio tracks in the menu, sound on Eurosport 4K** · 1 Dec 2026 · status: superseded by fix10 (aspect ratio broken)

On a Fire TV / Fire Stick or Google TV / Android TV: open the **Downloader** app, type **8127283** and press **Go**, then **Install**.

### New in fix9
* **The sound menu has every audio track again.** On HLS channels ExoPlayer kept only one audio track per format, so the menu had nothing to choose. Now every track is there; the automatic best choice still happens, and you can always pick another.
* **Sound on Eurosport 4K** (MP2 audio, which ExoPlayer can't decode on Fire TV): the automatic switch to VLC from fix8 never triggered; it does now. Tested: Eurosport 4K plays with sound through VLC (English, Romanian selectable) at 4K 50 Hz.
* The log lists every track, player state and error: `adb logcat -s DinboxFix`.
* Known problem: the aspect-ratio options didn't work properly with either player (fixed in fix10).

### Also included (everything from the earlier versions)
* fix8: **ExoPlayer first, VLC as automatic fallback**, and the audio track with the most channels your speakers can actually play.
* fix7: **Works on Fire TV / Fire OS 8:** the TV really switches refresh rate (display mode), and Dolby / 5.1 really reach the soundbar (VLC used stereo-only output on Amazon devices).
* fix6: **5.1 track chosen automatically** when a channel also has a stereo track in the same language.
* fix5: **Surround passthrough:** Dolby Digital, Dolby Digital Plus (Atmos), DTS, DTS-HD and TrueHD go untouched to the TV / soundbar / receiver.
* fix4: **Frame-rate matching that works on live channels:** retries until the stream's frame rate is known, or measures it.
* fix3: **VLC player and frame-rate matching:** the TV follows the channel (25/50 fps -> 50 Hz, NTSC -> 59.94 Hz, film -> 24 Hz); no more 23.976 Hz on PAL channels.
* fix2: **Auto-reconnect:** after a network hiccup the picture comes back by itself instead of staying black; thread-leak fix while buffering.
* fix1: **Memory-leak fix:** ExoPlayer instead of Android's built-in player, which made Fire OS's `mediaserver` grow ~9 MB/min until Dinbox was killed.

### Install
* **New to this?** Follow the [step-by-step guide for beginners](https://github.com/tassadaru/Dinbox-Reborn/blob/main/installer/README.en.md) (Fire TV, Google TV / Android TV / Nvidia Shield, or a Windows PC).
* On the TV, in the **Downloader** app, type the code **8127283** and press **Go**. Or type the full address:
  ```
  https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix9/Dinbox-2.6.1-fix9.apk
  ```
* Installs on top of any older Dinbox Reborn and keeps the login. Coming from the official Dinbox: uninstall it first (you log in again). Going back to an older version: uninstall first.
* Turn on your TV's *Match frame rate* and *Surround sound* settings: see the [settings table](https://github.com/tassadaru/Dinbox-Reborn/blob/main/README.en.md#settings-on-your-tv-for-the-best-picture-and-sound).

SHA-256 of `Dinbox-2.6.1-fix9.apk`: `9d283faf40cfa3aeb3d79d83694b40f7fd482602cc9fa6483ab77277d0b1a3fc`

Full history: [CHANGELOG](https://github.com/tassadaru/Dinbox-Reborn/blob/main/CHANGELOG.md)

<!-- dinbox-reborn-update versionCode=2060109 sha256=9d283faf40cfa3aeb3d79d83694b40f7fd482602cc9fa6483ab77277d0b1a3fc -->
