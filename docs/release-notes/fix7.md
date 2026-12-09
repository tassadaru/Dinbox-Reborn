**Dinbox Reborn 2.6.1-fix7: Rata de reîmprospătare și sunetul surround funcționează pe Fire TV** · versionCode 2060107 · 1 dec. 2026 · stare: ultima versiune doar cu VLC; testată pe Fire OS 8

## Cod Downloader / Downloader code: **4194790**

**Limba / Language:** [Română](#ro) · [English](#en)

<a name="ro"></a>

## Română

> Există o versiune mai nouă: **[cea mai nouă versiune](https://github.com/tassadaru/Dinbox-Reborn/releases/latest)**. Această pagină rămâne, ca toate versiunile să poată fi descărcate în continuare.

Pe un Fire TV / Fire Stick sau Google TV / Android TV: deschide aplicația **Downloader**, tastează **4194790** și apasă **Go**, apoi **Install**.

### Nou în fix7
* **Schimbarea ratei de reîmprospătare pe Fire OS 8:** Fire OS ignora indicația de rată de cadre; fix7 cere direct modul de afișare potrivit (metoda Amazon). Testat: canal de 25 fps -> 4K la 50 Hz.
* **Surround pe Fire TV:** VLC folosea OpenSL ES, doar stereo, pe orice dispozitiv Amazon, așa că passthrough-ul și 5.1 nu ajungeau niciodată la soundbar. fix7 folosește ieșirea audio normală din Android (AudioTrack). Testat pe un Fire TV Stick 4K.

### Include și (tot ce au versiunile anterioare)
* fix6: **Pista 5.1 aleasă automat** când un canal are și o pistă stereo în aceeași limbă.
* fix5: **Surround passthrough:** Dolby Digital, Dolby Digital Plus (Atmos), DTS, DTS-HD și TrueHD ajung neatinse la televizor / soundbar / receiver.
* fix4: **Potrivirea ratei de cadre funcționează pe canalele live:** întreabă din nou până se cunoaște rata de cadre a fluxului sau o măsoară.
* fix3: **Playerul VLC și potrivirea ratei de cadre:** televizorul urmează canalul (25/50 fps -> 50 Hz, NTSC -> 59,94 Hz, film -> 24 Hz); gata cu 23,976 Hz pe canalele PAL.
* fix2: **Reconectare automată:** după o întrerupere a rețelei imaginea revine singură, în loc să rămână neagră; rezolvată pierderea de fire de execuție la încărcare.
* fix1: **Rezolvarea scurgerii de memorie:** ExoPlayer în locul playerului încorporat în Android, care făcea ca `mediaserver` din Fire OS să crească ~9 MB/min până când Dinbox era oprit forțat.

### Instalare
* **E prima dată?** Urmează [ghidul pas cu pas pentru începători](https://github.com/tassadaru/Dinbox-Reborn/blob/main/installer/README.md) (Fire TV, Google TV / Android TV / Nvidia Shield sau un PC cu Windows).
* Pe televizor, în aplicația **Downloader**, tastează codul **4194790** și apasă **Go**. Sau tastează adresa completă:
  ```
  https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix7/Dinbox-2.6.1-fix7.apk
  ```
* Se instalează peste orice Dinbox Reborn mai vechi și păstrează autentificarea. Dacă vii de la Dinbox oficial: dezinstalează-l întâi (te autentifici din nou). Revenirea la o versiune mai veche: dezinstalează întâi.
* Activează pe televizor setările *Match frame rate* și *Surround sound*: vezi [tabelul de setări](https://github.com/tassadaru/Dinbox-Reborn/blob/main/README.md#setari).

SHA-256 pentru `Dinbox-2.6.1-fix7.apk`: `cebd9446f83f6b596a5c8c83a2b3f5744531bddc92510f0a34e303096f68b715`

Istoricul complet: [Istoricul versiunilor](https://github.com/tassadaru/Dinbox-Reborn/blob/main/README.md#istoric)

---

<a name="en"></a>

## English

> A newer version is available: **[latest release](https://github.com/tassadaru/Dinbox-Reborn/releases/latest)**. This page is kept so every version stays downloadable.

**Dinbox Reborn 2.6.1-fix7: Frame rate and surround that work on Fire TV** · 1 Dec 2026 · status: last VLC-only version; tested on Fire OS 8

On a Fire TV / Fire Stick or Google TV / Android TV: open the **Downloader** app, type **4194790** and press **Go**, then **Install**.

### New in fix7
* **Refresh-rate switch on Fire OS 8:** Fire OS ignored the frame-rate hint; fix7 asks for the matching display mode directly (Amazon's method). Tested: 25 fps channel -> 4K at 50 Hz.
* **Surround on Fire TV:** VLC used stereo-only OpenSL ES on every Amazon device, so passthrough and 5.1 never reached the soundbar. fix7 uses Android's normal audio output (AudioTrack). Tested on a Fire TV Stick 4K.

### Also included (everything from the earlier versions)
* fix6: **5.1 track chosen automatically** when a channel also has a stereo track in the same language.
* fix5: **Surround passthrough:** Dolby Digital, Dolby Digital Plus (Atmos), DTS, DTS-HD and TrueHD go untouched to the TV / soundbar / receiver.
* fix4: **Frame-rate matching that works on live channels:** retries until the stream's frame rate is known, or measures it.
* fix3: **VLC player and frame-rate matching:** the TV follows the channel (25/50 fps -> 50 Hz, NTSC -> 59.94 Hz, film -> 24 Hz); no more 23.976 Hz on PAL channels.
* fix2: **Auto-reconnect:** after a network hiccup the picture comes back by itself instead of staying black; thread-leak fix while buffering.
* fix1: **Memory-leak fix:** ExoPlayer instead of Android's built-in player, which made Fire OS's `mediaserver` grow ~9 MB/min until Dinbox was killed.

### Install
* **New to this?** Follow the [step-by-step guide for beginners](https://github.com/tassadaru/Dinbox-Reborn/blob/main/installer/README.en.md) (Fire TV, Google TV / Android TV / Nvidia Shield, or a Windows PC).
* On the TV, in the **Downloader** app, type the code **4194790** and press **Go**. Or type the full address:
  ```
  https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix7/Dinbox-2.6.1-fix7.apk
  ```
* Installs on top of any older Dinbox Reborn and keeps the login. Coming from the official Dinbox: uninstall it first (you log in again). Going back to an older version: uninstall first.
* Turn on your TV's *Match frame rate* and *Surround sound* settings: see the [settings table](https://github.com/tassadaru/Dinbox-Reborn/blob/main/README.en.md#settings-on-your-tv-for-the-best-picture-and-sound).

SHA-256 of `Dinbox-2.6.1-fix7.apk`: `cebd9446f83f6b596a5c8c83a2b3f5744531bddc92510f0a34e303096f68b715`

Full history: [CHANGELOG](https://github.com/tassadaru/Dinbox-Reborn/blob/main/CHANGELOG.md)

<!-- dinbox-reborn-update versionCode=2060107 sha256=cebd9446f83f6b596a5c8c83a2b3f5744531bddc92510f0a34e303096f68b715 -->
