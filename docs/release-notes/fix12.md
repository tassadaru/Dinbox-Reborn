**Dinbox Reborn 2.6.1-fix12: ExoPlayer nou (Media3), imaginea rămâne pe ecran când transmisia se oprește, fără sacadări** · versionCode 2060127 · 14 dec. 2026 · stare: cea mai nouă

## Cod Downloader / Downloader code: **4686929**

**Limba / Language:** [Română](#ro) · [English](#en)

<a name="ro"></a>

## Română

Pe un Fire TV / Fire Stick sau Google TV / Android TV: deschide aplicația **Downloader**, tastează **4686929** și apasă **Go**, apoi **Install**.

### Nou în fix12
* **Cea mai bună calitate (varianta 2060127).** Canalele și filmele pornesc direct la cea mai bună calitate pe care o poate reda dispozitivul (înainte, playerul pornea uneori de jos și filmele arătau mult mai slab). Valorile imposibile de cadre pe secundă trimise de unii furnizori (de exemplu 90000) sunt ignorate. Și VLC alege mereu cea mai bună calitate.
* **Cea mai bună rezoluție (varianta 2060126).** Dintre modurile de afișare cu rata exactă a canalului, Dinbox alege acum rezoluția cea mai bună (de exemplu 4K în loc de 1080p). Pe Fire TV-ul de test încearcă și modul de film pe care Fire OS îl ascunde aplicațiilor; dacă televizorul nu îl acceptă, Dinbox revine imediat la modul de dinainte.
* **Filmele (VOD) merg din nou.** Prima versiune fix12 nu putea reda filmele și reîncerca la nesfârșit; această reconstruire (numărul de versiune 2060125) o repară, iar aplicația o oferă ca actualizare.
* **Player nou: ExoPlayer de ultimă generație (Media3 1.11.1)** în loc de ExoPlayer 2.14.1 din 2021, pe Android 8 și mai nou (Fire OS 7/8, boxe Android TV): cinci ani de îmbunătățiri pentru live HLS, decodare, sunet și refacerea după erori. Toate reparațiile anterioare rămân (toate pistele audio, cel mai bun sunet pentru boxe, formatul imaginii, rata cadrelor, numărătoarea la flux gol, trecerea la VLC). Dispozitivele mai vechi păstrează vechiul ExoPlayer.
* **VLC nou: libVLC 3.7.8 (VLC 3.0.25)**, pachetul oficial VideoLAN, în loc de VLC 3.0.15: zece versiuni de reparații pentru decodare, sunet și transmisii live. VLC rămâne rezerva pentru canalele pe care ExoPlayer nu le poate reda. Aplicația are acum doar versiunile ARM folosite de toate Fire TV și boxele Android TV, deci e mai mică (53 MB în loc de 85 MB).
* **Imaginea rămâne pe ecran.** Când un canal care rula se oprește (furnizorul întrerupe transmisia pentru câteva clipe, legătura cade sau imaginea se blochează mai mult de 6 secunde), ultima imagine rămâne în loc de un ecran negru.
* **Un mesaj clar în mijlocul ecranului**, în română și engleză, pe înțelesul tuturor, spune ce s-a întâmplat și arată reîncercările, de ex. *Imaginea s-a oprit. Furnizorul a întrerupt transmisia pentru câteva clipe. Reconectez… încercarea 3 din 20 · următoarea în 2 s*. Dacă imaginea doar întârzie (între 2 și 6 secunde), spune că așteaptă semnalul.
* **Reconectare mai rapidă:** Dinbox cere imediat furnizorului un link nou pentru canal (înainte, portalul aștepta cam 5–15 secunde), apoi la fiecare 3 secunde, timp de cel mult un minut. Când merge: *Transmisia a revenit*. După un minut fără succes, mesajul îți propune alt canal, iar portalul furnizorului preia, ca înainte.
* Schimbarea canalului sau ieșirea din player oprește reîncercările.
* Mesajele pentru un canal care trimite un flux gol (din fix11) sunt acum și în engleză.
* **Fără sacadări pe Fire TV, Nvidia Shield, Xiaomi Mi Box S, Google TV Streamer și alte boxe Android TV:** Dinbox comută televizorul pe rata exactă a canalului și deosebește acum 23,976 de 24, 29,97 de 30 și 59,94 de 60 cadre/s (măsurate din marcajele de timp ale cadrelor). Dacă televizorul nu are exact acea rată, rămâne cum era (o rată aproape potrivită ar sacada).
* Te rog semnalează orice problemă; fix11 rămâne disponibilă.

### Include și (tot ce au versiunile anterioare)
* fix11: **Favoritele rămân pe televizor** (televizorul decide, contul de la furnizor urmează), **OK ținut apăsat** adaugă/elimină în orice listă, **ordinea ta** (listă, nume, dată, personalizată), liste actualizate imediat, copie de siguranță a favoritelor de pe PC, numărătoare la flux gol, versiunea pe ecranul de start, **actualizare automată de pe GitHub**, ordine fixă la pornire (actualizări, verificarea listei de canale, favorite).
* fix10: **Formatul imaginii funcționează cu ambele playere** (Fit, Zoom, Fill, 16:9, 4:3), **Fit implicit** și ținut minte; **fără acces la fotografii și fișiere media**.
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
* Pe televizor, în aplicația **Downloader**, tastează codul **4686929** și apasă **Go**. Sau tastează adresa completă:
  ```
  https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix12/Dinbox-2.6.1-fix12.apk
  ```
* Se instalează peste orice Dinbox Reborn mai vechi și păstrează autentificarea. Dacă vii de la Dinbox oficial: dezinstalează-l întâi (te autentifici din nou). Revenirea la o versiune mai veche: dezinstalează întâi.
* Activează pe televizor setările *Match frame rate* și *Surround sound*: vezi [tabelul de setări](https://github.com/tassadaru/Dinbox-Reborn/blob/main/README.md#setari).

SHA-256 pentru `Dinbox-2.6.1-fix12.apk`: `b5bfa0d83edeaf10f1d5eee5e383d3046798a7cd943a3f2b0ea421fd55085db7`

Istoricul complet: [Istoricul versiunilor](https://github.com/tassadaru/Dinbox-Reborn/blob/main/README.md#istoric)

---

<a name="en"></a>

## English

**Dinbox Reborn 2.6.1-fix12: New ExoPlayer (Media3), the picture stays on screen when the stream stops, no stutter** · 15 Dec 2026 · status: latest

On a Fire TV / Fire Stick or Google TV / Android TV: open the **Downloader** app, type **4686929** and press **Go**, then **Install**.

### New in fix12
* **The best quality (build 2060127).** Channels and films start straight at the best quality your device can play (before, the player sometimes started low and films looked much worse). Impossible frame rates some providers send (e.g. 90000) are ignored. VLC also always takes the best quality.
* **The best resolution (build 2060126).** Among the display modes with the channel's exact rate, Dinbox now picks the best resolution (for example 4K rather than 1080p). On the tested Fire TV it also tries the film mode Fire OS hides from apps; if the TV doesn't accept it, Dinbox goes straight back to the previous mode.
* **Films (VOD) play again.** The first fix12 build could not play films and kept retrying; this rebuild (version number 2060125) fixes it, and the app offers it as an update.
* **New player: the current ExoPlayer (Media3 1.11.1)** instead of the 2021 ExoPlayer 2.14.1, on Android 8 and newer (Fire OS 7/8, Android TV boxes): five years of improvements to live HLS, decoding, sound and error recovery. Every earlier fix stays (all audio tracks, best sound for your speakers, aspect ratio, frame rate, empty-stream countdown, switch to VLC). Older devices keep the old ExoPlayer.
* **New VLC: libVLC 3.7.8 (VLC 3.0.25)**, VideoLAN's official package, instead of VLC 3.0.15: ten releases of fixes for decoding, sound and live streams. VLC stays the fallback for channels ExoPlayer can't play. The app now carries only the ARM versions used by every Fire TV and Android TV box, so it is smaller (53 MB instead of 85 MB).
* **The picture stays on screen.** When a channel that was playing stops (the provider briefly interrupts the broadcast, the connection drops, or the picture is stuck for more than 6 seconds), the last picture stays instead of a black screen.
* **A clear message in the middle of the screen**, in Romanian and English and in plain words, says what happened and shows the retries, e.g. *The picture paused. The TV provider briefly interrupted the broadcast. Reconnecting… attempt 3 of 20 · next in 2 s*. If the picture is only late (2 to 6 seconds), it says it is waiting for the signal.
* **Faster reconnect:** Dinbox asks the provider for a fresh link for the channel at once (before, the portal waited about 5 to 15 seconds), then every 3 seconds for up to a minute. When it works: *The broadcast is back*. After a minute without success, the message suggests another channel and the provider's portal takes over, as before.
* Changing the channel or leaving the player stops the retries.
* The messages for a channel that sends an empty stream (from fix11) are now in English too.
* **No more stutter on Fire TV, Nvidia Shield, Xiaomi Mi Box S, Google TV Streamer and other Android TV boxes:** Dinbox switches the TV to the channel's exact rate and now tells 23.976 from 24, 29.97 from 30 and 59.94 from 60 frames per second (measured from the frames' timestamps). If the TV has no exact match, it is left as it is (a near miss would stutter).
* Please report anything odd; fix11 stays available.

### Also included (everything from the earlier versions)
* fix11: **Favourites stay on the TV** (the TV decides, your provider account follows), **hold OK** to add/remove on any list, **your own order** (list, name, date, custom), instant lists, favourites backup from a PC, empty-stream countdown, version on the start screen, **automatic update from GitHub**, fixed start-up order (update check, channel list check, favourites).
* fix10: **Aspect ratio that works with both players** (Fit, Zoom, Fill, 16:9, 4:3), **Fit by default** and remembered; **no access to photos and media**.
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
* On the TV, in the **Downloader** app, type the code **4686929** and press **Go**. Or type the full address:
  ```
  https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix12/Dinbox-2.6.1-fix12.apk
  ```
* Installs on top of any older Dinbox Reborn and keeps the login. Coming from the official Dinbox: uninstall it first (you log in again). Going back to an older version: uninstall first.
* Turn on your TV's *Match frame rate* and *Surround sound* settings: see the [settings table](https://github.com/tassadaru/Dinbox-Reborn/blob/main/README.en.md#settings-on-your-tv-for-the-best-picture-and-sound).

SHA-256 of `Dinbox-2.6.1-fix12.apk`: `b5bfa0d83edeaf10f1d5eee5e383d3046798a7cd943a3f2b0ea421fd55085db7`

Full history: [CHANGELOG](https://github.com/tassadaru/Dinbox-Reborn/blob/main/CHANGELOG.md)

<!-- dinbox-reborn-update versionCode=2060127 sha256=b5bfa0d83edeaf10f1d5eee5e383d3046798a7cd943a3f2b0ea421fd55085db7 -->
