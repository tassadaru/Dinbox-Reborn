**Dinbox Reborn 2.6.1-fix6: Pista 5.1 aleasă automat** · versionCode 2060106 · 1 dec. 2026 · stare: înlocuită de fix7

## Cod Downloader / Downloader code: **4293104**

**Limba / Language:** [Română](#ro) · [English](#en)

<a name="ro"></a>

## Română

> Există o versiune mai nouă: **[cea mai nouă versiune](https://github.com/tassadaru/Dinbox-Reborn/releases/latest)**. Această pagină rămâne, ca toate versiunile să poată fi descărcate în continuare.

Pe un Fire TV / Fire Stick sau Google TV / Android TV: deschide aplicația **Downloader**, tastează **4293104** și apasă **Go**, apoi **Install**.

### Nou în fix6
* La câteva secunde după ce pornește un canal, dacă altă pistă audio **în aceeași limbă** are mai multe canale (5.1 față de stereo), e redată aceea. La același număr de canale: Dolby Digital Plus > Dolby Digital > DTS. Limba nu se schimbă niciodată.
* Fiecare pistă audio și ce acceptă televizorul / soundbar-ul sunt înregistrate în jurnal.
* Probleme cunoscute: pe Fire TV tot doar stereo, iar pe Fire OS 8 televizorul poate rămâne la 60 Hz (ambele rezolvate în fix7).

### Include și (tot ce au versiunile anterioare)
* fix5: **Surround passthrough:** Dolby Digital, Dolby Digital Plus (Atmos), DTS, DTS-HD și TrueHD ajung neatinse la televizor / soundbar / receiver.
* fix4: **Potrivirea ratei de cadre funcționează pe canalele live:** întreabă din nou până se cunoaște rata de cadre a fluxului sau o măsoară.
* fix3: **Playerul VLC și potrivirea ratei de cadre:** televizorul urmează canalul (25/50 fps -> 50 Hz, NTSC -> 59,94 Hz, film -> 24 Hz); gata cu 23,976 Hz pe canalele PAL.
* fix2: **Reconectare automată:** după o întrerupere a rețelei imaginea revine singură, în loc să rămână neagră; rezolvată pierderea de fire de execuție la încărcare.
* fix1: **Rezolvarea scurgerii de memorie:** ExoPlayer în locul playerului încorporat în Android, care făcea ca `mediaserver` din Fire OS să crească ~9 MB/min până când Dinbox era oprit forțat.

### Instalare
* **E prima dată?** Urmează [ghidul pas cu pas pentru începători](https://github.com/tassadaru/Dinbox-Reborn/blob/main/installer/README.md) (Fire TV, Google TV / Android TV / Nvidia Shield sau un PC cu Windows).
* Pe televizor, în aplicația **Downloader**, tastează codul **4293104** și apasă **Go**. Sau tastează adresa completă:
  ```
  https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix6/Dinbox-2.6.1-fix6.apk
  ```
* Se instalează peste orice Dinbox Reborn mai vechi și păstrează autentificarea. Dacă vii de la Dinbox oficial: dezinstalează-l întâi (te autentifici din nou). Revenirea la o versiune mai veche: dezinstalează întâi.
* Activează pe televizor setările *Match frame rate* și *Surround sound*: vezi [tabelul de setări](https://github.com/tassadaru/Dinbox-Reborn/blob/main/README.md#setari).

SHA-256 pentru `Dinbox-2.6.1-fix6.apk`: `eca08f06b3fcb038d7bc68f8a10c60cf99549311b409b6fb1c66f72922cd855d`

Istoricul complet: [Istoricul versiunilor](https://github.com/tassadaru/Dinbox-Reborn/blob/main/README.md#istoric)

---

<a name="en"></a>

## English

> A newer version is available: **[latest release](https://github.com/tassadaru/Dinbox-Reborn/releases/latest)**. This page is kept so every version stays downloadable.

**Dinbox Reborn 2.6.1-fix6: 5.1 track chosen automatically** · 1 Dec 2026 · status: superseded by fix7

On a Fire TV / Fire Stick or Google TV / Android TV: open the **Downloader** app, type **4293104** and press **Go**, then **Install**.

### New in fix6
* A few seconds after a channel starts, if another audio track **in the same language** has more channels (5.1 vs stereo), it is played instead. Dolby Digital Plus > Dolby Digital > DTS at equal channels. The language never changes.
* Every audio track and what the TV / soundbar accepts is logged.
* Known problems: on Fire TV still stereo only, and on Fire OS 8 the TV can stay at 60 Hz (both fixed in fix7).

### Also included (everything from the earlier versions)
* fix5: **Surround passthrough:** Dolby Digital, Dolby Digital Plus (Atmos), DTS, DTS-HD and TrueHD go untouched to the TV / soundbar / receiver.
* fix4: **Frame-rate matching that works on live channels:** retries until the stream's frame rate is known, or measures it.
* fix3: **VLC player and frame-rate matching:** the TV follows the channel (25/50 fps -> 50 Hz, NTSC -> 59.94 Hz, film -> 24 Hz); no more 23.976 Hz on PAL channels.
* fix2: **Auto-reconnect:** after a network hiccup the picture comes back by itself instead of staying black; thread-leak fix while buffering.
* fix1: **Memory-leak fix:** ExoPlayer instead of Android's built-in player, which made Fire OS's `mediaserver` grow ~9 MB/min until Dinbox was killed.

### Install
* **New to this?** Follow the [step-by-step guide for beginners](https://github.com/tassadaru/Dinbox-Reborn/blob/main/installer/README.en.md) (Fire TV, Google TV / Android TV / Nvidia Shield, or a Windows PC).
* On the TV, in the **Downloader** app, type the code **4293104** and press **Go**. Or type the full address:
  ```
  https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix6/Dinbox-2.6.1-fix6.apk
  ```
* Installs on top of any older Dinbox Reborn and keeps the login. Coming from the official Dinbox: uninstall it first (you log in again). Going back to an older version: uninstall first.
* Turn on your TV's *Match frame rate* and *Surround sound* settings: see the [settings table](https://github.com/tassadaru/Dinbox-Reborn/blob/main/README.en.md#settings-on-your-tv-for-the-best-picture-and-sound).

SHA-256 of `Dinbox-2.6.1-fix6.apk`: `eca08f06b3fcb038d7bc68f8a10c60cf99549311b409b6fb1c66f72922cd855d`

Full history: [CHANGELOG](https://github.com/tassadaru/Dinbox-Reborn/blob/main/CHANGELOG.md)

<!-- dinbox-reborn-update versionCode=2060106 sha256=eca08f06b3fcb038d7bc68f8a10c60cf99549311b409b6fb1c66f72922cd855d -->
