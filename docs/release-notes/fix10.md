**Dinbox Reborn 2.6.1-fix10: Formatul imaginii funcționează, Fit implicit, fără acces la media** · versionCode 2060110 · 5 dec. 2026 · stare: versiunea anterioară (stabilă); testată pe Fire OS 8

## Cod Downloader / Downloader code: **2480019**

**Limba / Language:** [Română](#ro) · [English](#en)

<a name="ro"></a>

## Română

> Există o versiune mai nouă: **[cea mai nouă versiune](https://github.com/tassadaru/Dinbox-Reborn/releases/latest)**. Această pagină rămâne, ca toate versiunile să poată fi descărcate în continuare.

Pe un Fire TV / Fire Stick sau Google TV / Android TV: deschide aplicația **Downloader**, tastează **2480019** și apasă **Go**, apoi **Install**.

### Nou în fix10
* **Aceleași cinci opțiuni de format cu ExoPlayer și VLC, live și VOD:** Fit (implicit; forma originală, benzi negre), Zoom (umple ecranul, taie marginile; mărește de 4/3 când imaginea umple deja ecranul), Fill (întindere), 16:9 și 4:3.
* Rezolvat: opțiunile care nu făceau nimic pe VLC, opțiunile care se adunau, alegerea uitată la fiecare schimbare de canal, lipsa 4:3 pe ExoPlayer și VLC care forța 16:9 la fiecare imagine.
* **Fit este implicit** peste tot, inclusiv în fereastra mică de previzualizare; alegerea ta se păstrează între canale, VOD-uri și reporniri.
* **Fără acces la fotografii și fișiere media:** aplicația nu îl mai cere, iar actualizarea îl elimină acolo unde fusese permis. Un dispozitiv la care s-a răspuns Allow poate primi un alt ID și poate fi nevoie să te autentifici din nou.
* Testat pe un Fire TV Stick 4K: live și VOD, cu ExoPlayer și VLC.

### Include și (tot ce au versiunile anterioare)
* fix9: **Toate pistele audio în meniul de sunet** pe canalele HLS, iar **trecerea la VLC chiar funcționează** (sunet pe Eurosport 4K și pe alte canale pe care ExoPlayer nu le poate reda).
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
* Pe televizor, în aplicația **Downloader**, tastează codul **2480019** și apasă **Go**. Sau tastează adresa completă:
  ```
  https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix10/Dinbox-2.6.1-fix10.apk
  ```
* Se instalează peste orice Dinbox Reborn mai vechi și păstrează autentificarea. Dacă vii de la Dinbox oficial: dezinstalează-l întâi (te autentifici din nou). Revenirea la o versiune mai veche: dezinstalează întâi.
* Activează pe televizor setările *Match frame rate* și *Surround sound*: vezi [tabelul de setări](https://github.com/tassadaru/Dinbox-Reborn/blob/main/README.md#setari).

SHA-256 pentru `Dinbox-2.6.1-fix10.apk`: `386536c04f112e5f0c0d21c3a91495e027542834da3f4bf11b6e1196739b1393`

Istoricul complet: [Istoricul versiunilor](https://github.com/tassadaru/Dinbox-Reborn/blob/main/README.md#istoric)

---

<a name="en"></a>

## English

> A newer version is available: **[latest release](https://github.com/tassadaru/Dinbox-Reborn/releases/latest)**. This page is kept so every version stays downloadable.

**Dinbox Reborn 2.6.1-fix10: Aspect ratio that works, Fit by default, no media access** · 5 Dec 2026 · status: previous version (stable); tested on Fire OS 8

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
* **New to this?** Follow the [step-by-step guide for beginners](https://github.com/tassadaru/Dinbox-Reborn/blob/main/installer/README.en.md) (Fire TV, Google TV / Android TV / Nvidia Shield, or a Windows PC).
* On the TV, in the **Downloader** app, type the code **2480019** and press **Go**. Or type the full address:
  ```
  https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix10/Dinbox-2.6.1-fix10.apk
  ```
* Installs on top of any older Dinbox Reborn and keeps the login. Coming from the official Dinbox: uninstall it first (you log in again). Going back to an older version: uninstall first.
* Turn on your TV's *Match frame rate* and *Surround sound* settings: see the [settings table](https://github.com/tassadaru/Dinbox-Reborn/blob/main/README.en.md#settings-on-your-tv-for-the-best-picture-and-sound).

SHA-256 of `Dinbox-2.6.1-fix10.apk`: `386536c04f112e5f0c0d21c3a91495e027542834da3f4bf11b6e1196739b1393`

Full history: [CHANGELOG](https://github.com/tassadaru/Dinbox-Reborn/blob/main/CHANGELOG.md)

<!-- dinbox-reborn-update versionCode=2060110 sha256=386536c04f112e5f0c0d21c3a91495e027542834da3f4bf11b6e1196739b1393 -->
