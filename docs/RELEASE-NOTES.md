# Note de versiune / Release notes

Fiecare versiune are o secțiune în română și una în engleză. / Every release has a Romanian and an English section.

The text of every GitHub release, newest first. Each release lists **what is new in it and everything it includes from the earlier versions**, so the notes add up: the latest release describes the whole app.
Generated from one list by `scripts/release-notes.py`; one file per release is in [`docs/release-notes/`](release-notes/). To put them on the GitHub release pages, run [`scripts/Update-Release-Notes.bat`](../scripts/Update-Release-Notes.bat) (uses your own GitHub login), or open each release, click **Edit** and paste the text.

---

## v2.6.1-fix12

**Dinbox Reborn 2.6.1-fix12: ExoPlayer nou (Media3), imaginea rămâne pe ecran când transmisia se oprește, fără sacadări** · versionCode 2060127 · 14 dec. 2026 · stare: cea mai nouă

## Cod Downloader / Downloader code: **4686929**

**Limba / Language:** [Română](#ro-fix12) · [English](#en-fix12)

<a name="ro-fix12"></a>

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

<a name="en-fix12"></a>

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

---

## v2.6.1-fix11

**Dinbox Reborn 2.6.1-fix11: Favorite pe televizor, OK ținut apăsat pentru a adăuga sau elimina, ordinea ta** · versionCode 2060122 · 11 dec. 2026 · stare: versiunea anterioară (stabilă); testată pe Fire OS 8

## Cod Downloader / Downloader code: **9482754**

**Limba / Language:** [Română](#ro-fix11) · [English](#en-fix11)

<a name="ro-fix11"></a>

## Română

> Există o versiune mai nouă: **[cea mai nouă versiune](https://github.com/tassadaru/Dinbox-Reborn/releases/latest)**. Această pagină rămâne, ca toate versiunile să poată fi descărcate în continuare.

Pe un Fire TV / Fire Stick sau Google TV / Android TV: deschide aplicația **Downloader**, tastează **9482754** și apasă **Go**, apoi **Install**.

### Nou în fix11
* **Favoritele sunt păstrate pe televizor**; favoritele actuale sunt copiate o singură dată, la prima pornire. Sunt salvate în spațiul privat al aplicației (câțiva KB fiecare, cu o siglă sau un poster mic); fără acces la fișierele media.
* **Televizorul decide, furnizorul urmează:** după copierea unică, favoritele trăiesc pe televizor; ce adaugi sau elimini este trimis imediat în contul de la furnizor, iar dacă lista furnizorului diferă (alt dispozitiv, aplicația oficială, o resetare), este rescrisă de pe televizor la pornirea următoare. Furnizorul nu schimbă niciodată favoritele de pe televizor. Ordinea, istoricul numelor/siglelor și intrările gri rămân pe televizor.
* **Favoritele rezistă schimbărilor furnizorului:** fiecare își amintește ultimele 3 nume și sigle/postere, așa că urmează un canal renumerotat, redenumit, cu siglă nouă sau adăugat din nou (un canal SD care dispare trece la varianta HD). Unul care nu mai poate fi găsit e păstrat 90 de zile, gri și marcat *indisponibil*, la finalul listei Favorite.
* **Ține apăsat OK (cam o jumătate de secundă)** pe orice canal sau film ca să-l adaugi sau să-l elimini, în orice listă, cu un mesaj scurt în mijlocul ecranului. Listele se actualizează imediat, iar cursorul rămâne pe loc.
* **OK ținut apăsat = un meniu, cu orice telecomandă** (Fire TV, Xiaomi Mi Box S, Google TV Streamer, alte boxe Android TV): în **Favorite** oferă **Redă**, **Mută…** (Mai sus sau Mai jos, apoi continui cu săgețile, Primul, Ultimul, Mutare liberă cu săgețile, Ordine automată: listă / nume / dată / personalizată; merge și când Favorite e o listă, și când e o grilă de casete) și **Elimină**; în **orice altă listă** (canale sau filme) **Redă** și **Adaugă la favorite** sau **Elimină din favorite**. **OK** scurt redă întotdeauna.
* **Ordinea ta pentru canalele favorite:** în Favorite, **Meniu ☰** schimbă între *ca în lista canalelor*, *după nume*, *după data adăugării* și *personalizată*; **⏪ / ⏩** mută canalul selectat în sus sau în jos. Se păstrează după repornire. Un mesaj explică asta primele 3 dăți când deschizi Favorite.
* Ecranul **edit list** al furnizorului salvează și el favoritele pe televizor (canalele ascunse și controlul parental merg în continuare la furnizor).
* **Copie de siguranță a favoritelor de pe un PC cu Windows:** `installer\Backup-Favourites.bat` și `Restore-Favourites.bat` copiază doar favoritele (nu și autentificarea) prin rețea, cu adb.
* **Canal care trimite un flux gol:** în loc de un *Connection error* fără sfârșit, o numărătoare în mijlocul ecranului reîncearcă la fiecare 10 secunde, de 6 ori, apoi spune că acel canal nu e disponibil acum.
* **Versiunea și numărul build-ului** apar sub ID-ul de utilizator, pe ecranul de start.
* **Ordinea la pornire:** 1. verificarea actualizărilor, 2. lista de canale a furnizorului, comparată cu pornirea anterioară (canale noi, dispărute, redenumite, intrări stricate), 3. reîmprospătarea favoritelor; un mesaj scurt dacă favorite au fost urmărite sau au devenit indisponibile.
* **Actualizare automată de pe GitHub:** primul lucru la pornire (și la fiecare 12 ore cât aplicația rămâne deschisă) verifică dacă există o versiune Dinbox Reborn mai nouă. Dacă există, ecranul de start oferă **Actualizează / Mai târziu / Sari peste**. Actualizează descarcă APK-ul direct de pe GitHub, verifică SHA-256 față de versiunea publicată, iar Fire TV arată ecranul de instalare (apasă **Install**); autentificarea, setările și favoritele rămân. O singură dată, permite *Settings > My Fire TV > Developer Options > Install unknown apps > Dinbox* (Fire TV închide Dinbox atunci; deschide-l din nou și actualizarea continuă, fără o nouă descărcare). Se trimite o singură cerere simplă către GitHub; actualizarea proprie a portalului furnizorului (Dinbox oficial) este oprită.
* Testată pe un Fire TV Stick 4K (Fire OS 8); meniurile OK ținut apăsat și mutarea favoritelor și pe Xiaomi Mi Box S și Google TV Streamer. Te rog semnalează orice problemă; fix10 rămâne disponibilă.

### Include și (tot ce au versiunile anterioare)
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
* Pe televizor, în aplicația **Downloader**, tastează codul **9482754** și apasă **Go**. Sau tastează adresa completă:
  ```
  https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix11/Dinbox-2.6.1-fix11.apk
  ```
* Se instalează peste orice Dinbox Reborn mai vechi și păstrează autentificarea. Dacă vii de la Dinbox oficial: dezinstalează-l întâi (te autentifici din nou). Revenirea la o versiune mai veche: dezinstalează întâi.
* Activează pe televizor setările *Match frame rate* și *Surround sound*: vezi [tabelul de setări](https://github.com/tassadaru/Dinbox-Reborn/blob/main/README.md#setari).

SHA-256 pentru `Dinbox-2.6.1-fix11.apk`: `a922a5c619faca81d2ee6448c08a97eb399c7a54c0fe5b71102788130c5c07d9`

Istoricul complet: [Istoricul versiunilor](https://github.com/tassadaru/Dinbox-Reborn/blob/main/README.md#istoric)

---

<a name="en-fix11"></a>

## English

> A newer version is available: **[latest release](https://github.com/tassadaru/Dinbox-Reborn/releases/latest)**. This page is kept so every version stays downloadable.

**Dinbox Reborn 2.6.1-fix11: Favourites on the TV, hold OK to add or remove, your own order** · 11 Dec 2026 · status: previous version (stable); tested on Fire OS 8

On a Fire TV / Fire Stick or Google TV / Android TV: open the **Downloader** app, type **9482754** and press **Go**, then **Install**.

### New in fix11
* **Favourites are kept on the TV**; your current favourites are copied once at the first start. Stored in the app's private storage (a few KB each, with a small logo or poster); no media permission.
* **The TV decides, the provider follows:** after the one-time copy, favourites live on the TV; what you add or remove is sent to your provider account at once, and if the provider's list differs (another device, the official app, a reset), it is overwritten from the TV at the next start. The provider never changes the TV's favourites. Order, name/logo history and greyed placeholders stay on the TV.
* **Favourites survive provider changes:** each one remembers its last 3 names and logos/posters, so it follows a channel that is renumbered, renamed, given a new logo or re-added (an SD channel that disappears moves to its HD version). One that can't be found is kept for 90 days, greyed out and marked *unavailable*, at the end of Favorites.
* **Hold OK (about half a second)** on any channel or film opens a menu to play it or add/remove it, in every list, with a short message in the middle of the screen. Lists update at once and the cursor stays where it is.
* **Hold OK = a menu, with any remote** (Fire TV, Xiaomi Mi Box S, Google TV Streamer, other Android TV boxes): in **Favorites** it offers **Play**, **Move…** (Up or Down then keep moving with the arrows, To the top, To the bottom, Free move with the arrows, Sort by list / name / date / custom; works whether Favorites shows a list or a grid of tiles) and **Remove**; in **any other list** (channels or films) **Play** and **Add to favourites** or **Remove from favourites**. A short **OK** always plays.
* **Your own order for favourite channels:** in Favorites, **Menu ☰** switches between *as in the channel list*, *by name*, *by date added* and *custom*; **⏪ / ⏩** move the highlighted channel up or down. Kept after restarts. A tip explains it the first 3 times Favorites opens.
* The provider's **edit list** screen also saves favourites on the TV (hidden channels and parental control still go to the provider).
* **Favourites backup from a Windows PC:** `installer\Backup-Favourites.bat` and `Restore-Favourites.bat` copy only the favourites (not the login) over the network with adb.
* **Channel that sends an empty stream:** instead of an endless *Connection error*, a countdown in the middle of the screen retries every 10 seconds, 6 times, then says the channel isn't available right now.
* **Version and build number** shown under the user ID on the start screen.
* **Start-up order:** 1. update check, 2. the provider's channel list, checked against the last start (new, gone, renamed, broken entries), 3. favourites refreshed; a short message if favourites were followed or became unavailable.
* **Automatic update from GitHub:** first thing at start (and every 12 h while it stays on) it checks for a newer Dinbox Reborn release. If there is one, the start screen offers **Update / Later / Skip**. Update downloads the APK straight from GitHub, checks its SHA-256 against the release, and Fire TV shows its install screen (press **Install**); login, settings and favourites stay. Once, allow *Settings > My Fire TV > Developer Options > Install unknown apps > Dinbox* (Fire TV closes Dinbox when you do; open it again and the update carries on, without downloading again). Only one plain request goes to GitHub; the provider portal's own updater (official Dinbox) is switched off.
* Tested on a Fire TV Stick 4K (Fire OS 8); the hold-OK menus and moving favourites also on a Xiaomi Mi Box S and a Google TV Streamer. Please report anything odd; fix10 stays available.

### Also included (everything from the earlier versions)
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
* On the TV, in the **Downloader** app, type the code **9482754** and press **Go**. Or type the full address:
  ```
  https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix11/Dinbox-2.6.1-fix11.apk
  ```
* Installs on top of any older Dinbox Reborn and keeps the login. Coming from the official Dinbox: uninstall it first (you log in again). Going back to an older version: uninstall first.
* Turn on your TV's *Match frame rate* and *Surround sound* settings: see the [settings table](https://github.com/tassadaru/Dinbox-Reborn/blob/main/README.en.md#settings-on-your-tv-for-the-best-picture-and-sound).

SHA-256 of `Dinbox-2.6.1-fix11.apk`: `a922a5c619faca81d2ee6448c08a97eb399c7a54c0fe5b71102788130c5c07d9`

Full history: [CHANGELOG](https://github.com/tassadaru/Dinbox-Reborn/blob/main/CHANGELOG.md)

<!-- dinbox-reborn-update versionCode=2060122 sha256=a922a5c619faca81d2ee6448c08a97eb399c7a54c0fe5b71102788130c5c07d9 -->

---

## v2.6.1-fix10

**Dinbox Reborn 2.6.1-fix10: Formatul imaginii funcționează, Fit implicit, fără acces la media** · versionCode 2060110 · 5 dec. 2026 · stare: testată pe Fire OS 8

## Cod Downloader / Downloader code: **2480019**

**Limba / Language:** [Română](#ro-fix10) · [English](#en-fix10)

<a name="ro-fix10"></a>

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

<a name="en-fix10"></a>

## English

> A newer version is available: **[latest release](https://github.com/tassadaru/Dinbox-Reborn/releases/latest)**. This page is kept so every version stays downloadable.

**Dinbox Reborn 2.6.1-fix10: Aspect ratio that works, Fit by default, no media access** · 5 Dec 2026 · status: tested on Fire OS 8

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

---

## v2.6.1-fix9

**Dinbox Reborn 2.6.1-fix9: Toate pistele audio în meniu, sunet pe Eurosport 4K** · versionCode 2060109 · 1 dec. 2026 · stare: înlocuită de fix10 (formatul imaginii nu funcționa)

## Cod Downloader / Downloader code: **8127283**

**Limba / Language:** [Română](#ro-fix9) · [English](#en-fix9)

<a name="ro-fix9"></a>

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

<a name="en-fix9"></a>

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

---

## v2.6.1-fix8

**Dinbox Reborn 2.6.1-fix8: Întâi ExoPlayer, VLC ca rezervă, cea mai bună pistă audio** · versionCode 2060108 · 1 dec. 2026 · stare: înlocuită de fix9 (trecerea la VLC nu se declanșa)

## Cod Downloader / Downloader code: **7533711**

**Limba / Language:** [Română](#ro-fix8) · [English](#en-fix8)

<a name="ro-fix8"></a>

## Română

> Există o versiune mai nouă: **[cea mai nouă versiune](https://github.com/tassadaru/Dinbox-Reborn/releases/latest)**. Această pagină rămâne, ca toate versiunile să poată fi descărcate în continuare.

Pe un Fire TV / Fire Stick sau Google TV / Android TV: deschide aplicația **Downloader**, tastează **7533711** și apasă **Go**, apoi **Install**.

### Nou în fix8
* **ExoPlayer este playerul principal; VLC preia singur** un canal pe care ExoPlayer nu îl poate reda (eroare de decodor sau de format al fluxului, ori nicio pistă audio/video redabilă). Canalul următor pornește iar cu ExoPlayer.
* **Cea mai bună pistă audio pentru ce e conectat:** citește ce acceptă televizorul / soundbar-ul / receiverul prin HDMI (formatele Dolby passthrough, numărul de canale PCM) și redă pista cu cele mai multe canale care ajung efectiv la difuzoare; o pistă stereo adevărată pe ieșirile stereo. Nu schimbă niciodată limba; alegerea ta din meniul audio din Dinbox are prioritate.
* **Dolby passthrough cu ExoPlayer:** decodoarele dispozitivului și HDMI passthrough sunt folosite primele, FFmpeg doar ca rezervă (transforma Dolby în PCM).
* **Potrivirea ratei de cadre cu ambele playere;** indicația greșită a ExoPlayer (23,976 Hz) e dezactivată. Testat: canal de 25 fps -> 4K la 50 Hz.
* Setarea de player din Dinbox nu mai e folosită (portalul își restaura mereu alegerea salvată).
* Probleme cunoscute: trecerea la VLC nu se producea (fără sunet pe Eurosport 4K), iar canalele HLS arătau o singură pistă audio (ambele rezolvate în fix9).

### Include și (tot ce au versiunile anterioare)
* fix7: **Funcționează pe Fire TV / Fire OS 8:** televizorul chiar schimbă rata de reîmprospătare (modul de afișare), iar Dolby / 5.1 chiar ajung la soundbar (VLC folosea o ieșire doar stereo pe dispozitivele Amazon).
* fix6: **Pista 5.1 aleasă automat** când un canal are și o pistă stereo în aceeași limbă.
* fix5: **Surround passthrough:** Dolby Digital, Dolby Digital Plus (Atmos), DTS, DTS-HD și TrueHD ajung neatinse la televizor / soundbar / receiver.
* fix4: **Potrivirea ratei de cadre funcționează pe canalele live:** întreabă din nou până se cunoaște rata de cadre a fluxului sau o măsoară.
* fix3: **Playerul VLC și potrivirea ratei de cadre:** televizorul urmează canalul (25/50 fps -> 50 Hz, NTSC -> 59,94 Hz, film -> 24 Hz); gata cu 23,976 Hz pe canalele PAL.
* fix2: **Reconectare automată:** după o întrerupere a rețelei imaginea revine singură, în loc să rămână neagră; rezolvată pierderea de fire de execuție la încărcare.
* fix1: **Rezolvarea scurgerii de memorie:** ExoPlayer în locul playerului încorporat în Android, care făcea ca `mediaserver` din Fire OS să crească ~9 MB/min până când Dinbox era oprit forțat.

### Instalare
* **E prima dată?** Urmează [ghidul pas cu pas pentru începători](https://github.com/tassadaru/Dinbox-Reborn/blob/main/installer/README.md) (Fire TV, Google TV / Android TV / Nvidia Shield sau un PC cu Windows).
* Pe televizor, în aplicația **Downloader**, tastează codul **7533711** și apasă **Go**. Sau tastează adresa completă:
  ```
  https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix8/Dinbox-2.6.1-fix8.apk
  ```
* Se instalează peste orice Dinbox Reborn mai vechi și păstrează autentificarea. Dacă vii de la Dinbox oficial: dezinstalează-l întâi (te autentifici din nou). Revenirea la o versiune mai veche: dezinstalează întâi.
* Activează pe televizor setările *Match frame rate* și *Surround sound*: vezi [tabelul de setări](https://github.com/tassadaru/Dinbox-Reborn/blob/main/README.md#setari).

SHA-256 pentru `Dinbox-2.6.1-fix8.apk`: `7e8d22f916e4508449468165bf88c041545ac9b1c1d4799bc40da68ac5b928b6`

Istoricul complet: [Istoricul versiunilor](https://github.com/tassadaru/Dinbox-Reborn/blob/main/README.md#istoric)

---

<a name="en-fix8"></a>

## English

> A newer version is available: **[latest release](https://github.com/tassadaru/Dinbox-Reborn/releases/latest)**. This page is kept so every version stays downloadable.

**Dinbox Reborn 2.6.1-fix8: ExoPlayer first, VLC fallback, best audio track** · 1 Dec 2026 · status: superseded by fix9 (the VLC fallback never triggered)

On a Fire TV / Fire Stick or Google TV / Android TV: open the **Downloader** app, type **7533711** and press **Go**, then **Install**.

### New in fix8
* **ExoPlayer is the main player; VLC takes over by itself** on a channel ExoPlayer can't play (decoder or stream-format error, or no playable audio/video track). The next channel starts with ExoPlayer again.
* **Best audio track for what is connected:** reads what the TV / soundbar / receiver accepts over HDMI (Dolby passthrough formats, number of PCM channels) and plays the track with the most channels that actually reaches the speakers; a real stereo track on stereo outputs. Never changes the language; your own pick in Dinbox's audio menu wins.
* **Dolby passthrough with ExoPlayer:** the device's decoders and HDMI passthrough come first, FFmpeg only as backup (it turned Dolby into PCM).
* **Frame-rate matching with both players;** ExoPlayer's own wrong hint (23.976 Hz) is switched off. Tested: 25 fps channel -> 4K at 50 Hz.
* Dinbox's own player setting is no longer used (the portal kept restoring its saved choice).
* Known problems: the switch to VLC never happened (no sound on Eurosport 4K), and HLS channels showed only one audio track (both fixed in fix9).

### Also included (everything from the earlier versions)
* fix7: **Works on Fire TV / Fire OS 8:** the TV really switches refresh rate (display mode), and Dolby / 5.1 really reach the soundbar (VLC used stereo-only output on Amazon devices).
* fix6: **5.1 track chosen automatically** when a channel also has a stereo track in the same language.
* fix5: **Surround passthrough:** Dolby Digital, Dolby Digital Plus (Atmos), DTS, DTS-HD and TrueHD go untouched to the TV / soundbar / receiver.
* fix4: **Frame-rate matching that works on live channels:** retries until the stream's frame rate is known, or measures it.
* fix3: **VLC player and frame-rate matching:** the TV follows the channel (25/50 fps -> 50 Hz, NTSC -> 59.94 Hz, film -> 24 Hz); no more 23.976 Hz on PAL channels.
* fix2: **Auto-reconnect:** after a network hiccup the picture comes back by itself instead of staying black; thread-leak fix while buffering.
* fix1: **Memory-leak fix:** ExoPlayer instead of Android's built-in player, which made Fire OS's `mediaserver` grow ~9 MB/min until Dinbox was killed.

### Install
* **New to this?** Follow the [step-by-step guide for beginners](https://github.com/tassadaru/Dinbox-Reborn/blob/main/installer/README.en.md) (Fire TV, Google TV / Android TV / Nvidia Shield, or a Windows PC).
* On the TV, in the **Downloader** app, type the code **7533711** and press **Go**. Or type the full address:
  ```
  https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix8/Dinbox-2.6.1-fix8.apk
  ```
* Installs on top of any older Dinbox Reborn and keeps the login. Coming from the official Dinbox: uninstall it first (you log in again). Going back to an older version: uninstall first.
* Turn on your TV's *Match frame rate* and *Surround sound* settings: see the [settings table](https://github.com/tassadaru/Dinbox-Reborn/blob/main/README.en.md#settings-on-your-tv-for-the-best-picture-and-sound).

SHA-256 of `Dinbox-2.6.1-fix8.apk`: `7e8d22f916e4508449468165bf88c041545ac9b1c1d4799bc40da68ac5b928b6`

Full history: [CHANGELOG](https://github.com/tassadaru/Dinbox-Reborn/blob/main/CHANGELOG.md)

<!-- dinbox-reborn-update versionCode=2060108 sha256=7e8d22f916e4508449468165bf88c041545ac9b1c1d4799bc40da68ac5b928b6 -->

---

## v2.6.1-fix7

**Dinbox Reborn 2.6.1-fix7: Rata de reîmprospătare și sunetul surround funcționează pe Fire TV** · versionCode 2060107 · 1 dec. 2026 · stare: ultima versiune doar cu VLC; testată pe Fire OS 8

## Cod Downloader / Downloader code: **4194790**

**Limba / Language:** [Română](#ro-fix7) · [English](#en-fix7)

<a name="ro-fix7"></a>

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

<a name="en-fix7"></a>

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

---

## v2.6.1-fix6

**Dinbox Reborn 2.6.1-fix6: Pista 5.1 aleasă automat** · versionCode 2060106 · 1 dec. 2026 · stare: înlocuită de fix7

## Cod Downloader / Downloader code: **4293104**

**Limba / Language:** [Română](#ro-fix6) · [English](#en-fix6)

<a name="ro-fix6"></a>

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

<a name="en-fix6"></a>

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

---

## v2.6.1-fix5

**Dinbox Reborn 2.6.1-fix5: Sunet surround passthrough** · versionCode 2060105 · 1 dec. 2026 · stare: înlocuită

## Cod Downloader / Downloader code: **1307992**

**Limba / Language:** [Română](#ro-fix5) · [English](#en-fix5)

<a name="ro-fix5"></a>

## Română

> Există o versiune mai nouă: **[cea mai nouă versiune](https://github.com/tassadaru/Dinbox-Reborn/releases/latest)**. Această pagină rămâne, ca toate versiunile să poată fi descărcate în continuare.

Pe un Fire TV / Fire Stick sau Google TV / Android TV: deschide aplicația **Downloader**, tastează **1307992** și apasă **Go**, apoi **Install**.

### Nou în fix5
* **Surround passthrough** cu VLC: Dolby Digital (AC-3), Dolby Digital Plus (E-AC-3, inclusiv Atmos), DTS, DTS-HD și Dolby TrueHD ajung neatinse la televizor, soundbar sau receiver; celelalte formate sunt decodate în până la 8 canale.
* Decide setarea surround a dispozitivului (*Stereo* / *Never* = stereo).
* Problemă cunoscută: pe Fire TV sunetul era tot stereo (rezolvat în fix7).

### Include și (tot ce au versiunile anterioare)
* fix4: **Potrivirea ratei de cadre funcționează pe canalele live:** întreabă din nou până se cunoaște rata de cadre a fluxului sau o măsoară.
* fix3: **Playerul VLC și potrivirea ratei de cadre:** televizorul urmează canalul (25/50 fps -> 50 Hz, NTSC -> 59,94 Hz, film -> 24 Hz); gata cu 23,976 Hz pe canalele PAL.
* fix2: **Reconectare automată:** după o întrerupere a rețelei imaginea revine singură, în loc să rămână neagră; rezolvată pierderea de fire de execuție la încărcare.
* fix1: **Rezolvarea scurgerii de memorie:** ExoPlayer în locul playerului încorporat în Android, care făcea ca `mediaserver` din Fire OS să crească ~9 MB/min până când Dinbox era oprit forțat.

### Instalare
* **E prima dată?** Urmează [ghidul pas cu pas pentru începători](https://github.com/tassadaru/Dinbox-Reborn/blob/main/installer/README.md) (Fire TV, Google TV / Android TV / Nvidia Shield sau un PC cu Windows).
* Pe televizor, în aplicația **Downloader**, tastează codul **1307992** și apasă **Go**. Sau tastează adresa completă:
  ```
  https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix5/Dinbox-2.6.1-fix5.apk
  ```
* Se instalează peste orice Dinbox Reborn mai vechi și păstrează autentificarea. Dacă vii de la Dinbox oficial: dezinstalează-l întâi (te autentifici din nou). Revenirea la o versiune mai veche: dezinstalează întâi.
* Activează pe televizor setările *Match frame rate* și *Surround sound*: vezi [tabelul de setări](https://github.com/tassadaru/Dinbox-Reborn/blob/main/README.md#setari).

SHA-256 pentru `Dinbox-2.6.1-fix5.apk`: `73aece11ebd1d6fecac356f84be325e57e5f458afc9ee636227c07b75b4b9005`

Istoricul complet: [Istoricul versiunilor](https://github.com/tassadaru/Dinbox-Reborn/blob/main/README.md#istoric)

---

<a name="en-fix5"></a>

## English

> A newer version is available: **[latest release](https://github.com/tassadaru/Dinbox-Reborn/releases/latest)**. This page is kept so every version stays downloadable.

**Dinbox Reborn 2.6.1-fix5: Surround sound passthrough** · 1 Dec 2026 · status: superseded

On a Fire TV / Fire Stick or Google TV / Android TV: open the **Downloader** app, type **1307992** and press **Go**, then **Install**.

### New in fix5
* **Surround passthrough** with VLC: Dolby Digital (AC-3), Dolby Digital Plus (E-AC-3, incl. Atmos), DTS, DTS-HD and Dolby TrueHD go untouched to the TV, soundbar or receiver; other formats are decoded to up to 8 channels.
* The device's own surround setting decides (*Stereo* / *Never* = stereo).
* Known problem: on Fire TV the sound was still stereo (fixed in fix7).

### Also included (everything from the earlier versions)
* fix4: **Frame-rate matching that works on live channels:** retries until the stream's frame rate is known, or measures it.
* fix3: **VLC player and frame-rate matching:** the TV follows the channel (25/50 fps -> 50 Hz, NTSC -> 59.94 Hz, film -> 24 Hz); no more 23.976 Hz on PAL channels.
* fix2: **Auto-reconnect:** after a network hiccup the picture comes back by itself instead of staying black; thread-leak fix while buffering.
* fix1: **Memory-leak fix:** ExoPlayer instead of Android's built-in player, which made Fire OS's `mediaserver` grow ~9 MB/min until Dinbox was killed.

### Install
* **New to this?** Follow the [step-by-step guide for beginners](https://github.com/tassadaru/Dinbox-Reborn/blob/main/installer/README.en.md) (Fire TV, Google TV / Android TV / Nvidia Shield, or a Windows PC).
* On the TV, in the **Downloader** app, type the code **1307992** and press **Go**. Or type the full address:
  ```
  https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix5/Dinbox-2.6.1-fix5.apk
  ```
* Installs on top of any older Dinbox Reborn and keeps the login. Coming from the official Dinbox: uninstall it first (you log in again). Going back to an older version: uninstall first.
* Turn on your TV's *Match frame rate* and *Surround sound* settings: see the [settings table](https://github.com/tassadaru/Dinbox-Reborn/blob/main/README.en.md#settings-on-your-tv-for-the-best-picture-and-sound).

SHA-256 of `Dinbox-2.6.1-fix5.apk`: `73aece11ebd1d6fecac356f84be325e57e5f458afc9ee636227c07b75b4b9005`

Full history: [CHANGELOG](https://github.com/tassadaru/Dinbox-Reborn/blob/main/CHANGELOG.md)

<!-- dinbox-reborn-update versionCode=2060105 sha256=73aece11ebd1d6fecac356f84be325e57e5f458afc9ee636227c07b75b4b9005 -->

---

## v2.6.1-fix4

**Dinbox Reborn 2.6.1-fix4: Potrivirea ratei de cadre pe canalele live** · versionCode 2060104 · 1 dec. 2026 · stare: înlocuită

## Cod Downloader / Downloader code: **7785890**

**Limba / Language:** [Română](#ro-fix4) · [English](#en-fix4)

<a name="ro-fix4"></a>

## Română

> Există o versiune mai nouă: **[cea mai nouă versiune](https://github.com/tassadaru/Dinbox-Reborn/releases/latest)**. Această pagină rămâne, ca toate versiunile să poată fi descărcate în continuare.

Pe un Fire TV / Fire Stick sau Google TV / Android TV: deschide aplicația **Downloader**, tastează **7785890** și apasă **Go**, apoi **Install**.

### Nou în fix4
* fix3 întreba VLC o singură dată, prea devreme, care e rata de cadre, așa că televizorul rămânea la 60 Hz pe canalele live. fix4 întreabă din nou timp de aproximativ 12 s și, dacă fluxul nu declară niciuna, **măsoară** rata de cadre (cam 3 s) și o rotunjește la 23,976 / 25 / 29,97 / 50 / 59,94.
* Jurnal detaliat: `adb logcat -s DinboxFix`.

### Include și (tot ce au versiunile anterioare)
* fix3: **Playerul VLC și potrivirea ratei de cadre:** televizorul urmează canalul (25/50 fps -> 50 Hz, NTSC -> 59,94 Hz, film -> 24 Hz); gata cu 23,976 Hz pe canalele PAL.
* fix2: **Reconectare automată:** după o întrerupere a rețelei imaginea revine singură, în loc să rămână neagră; rezolvată pierderea de fire de execuție la încărcare.
* fix1: **Rezolvarea scurgerii de memorie:** ExoPlayer în locul playerului încorporat în Android, care făcea ca `mediaserver` din Fire OS să crească ~9 MB/min până când Dinbox era oprit forțat.

### Instalare
* **E prima dată?** Urmează [ghidul pas cu pas pentru începători](https://github.com/tassadaru/Dinbox-Reborn/blob/main/installer/README.md) (Fire TV, Google TV / Android TV / Nvidia Shield sau un PC cu Windows).
* Pe televizor, în aplicația **Downloader**, tastează codul **7785890** și apasă **Go**. Sau tastează adresa completă:
  ```
  https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix4/Dinbox-2.6.1-fix4.apk
  ```
* Se instalează peste orice Dinbox Reborn mai vechi și păstrează autentificarea. Dacă vii de la Dinbox oficial: dezinstalează-l întâi (te autentifici din nou). Revenirea la o versiune mai veche: dezinstalează întâi.
* Activează pe televizor setările *Match frame rate* și *Surround sound*: vezi [tabelul de setări](https://github.com/tassadaru/Dinbox-Reborn/blob/main/README.md#setari).

SHA-256 pentru `Dinbox-2.6.1-fix4.apk`: `155902846cb2393db73e72f43a27cbaaa24adcd823e8bc95b409ebfa99cf3a88`

Istoricul complet: [Istoricul versiunilor](https://github.com/tassadaru/Dinbox-Reborn/blob/main/README.md#istoric)

---

<a name="en-fix4"></a>

## English

> A newer version is available: **[latest release](https://github.com/tassadaru/Dinbox-Reborn/releases/latest)**. This page is kept so every version stays downloadable.

**Dinbox Reborn 2.6.1-fix4: Frame-rate matching on live channels** · 1 Dec 2026 · status: superseded

On a Fire TV / Fire Stick or Google TV / Android TV: open the **Downloader** app, type **7785890** and press **Go**, then **Install**.

### New in fix4
* fix3 asked VLC for the frame rate once, too early, so the TV stayed at 60 Hz on live channels. fix4 asks again for about 12 s and, if the stream states none, **measures** the frame rate (about 3 s) and snaps it to 23.976 / 25 / 29.97 / 50 / 59.94.
* Detailed log: `adb logcat -s DinboxFix`.

### Also included (everything from the earlier versions)
* fix3: **VLC player and frame-rate matching:** the TV follows the channel (25/50 fps -> 50 Hz, NTSC -> 59.94 Hz, film -> 24 Hz); no more 23.976 Hz on PAL channels.
* fix2: **Auto-reconnect:** after a network hiccup the picture comes back by itself instead of staying black; thread-leak fix while buffering.
* fix1: **Memory-leak fix:** ExoPlayer instead of Android's built-in player, which made Fire OS's `mediaserver` grow ~9 MB/min until Dinbox was killed.

### Install
* **New to this?** Follow the [step-by-step guide for beginners](https://github.com/tassadaru/Dinbox-Reborn/blob/main/installer/README.en.md) (Fire TV, Google TV / Android TV / Nvidia Shield, or a Windows PC).
* On the TV, in the **Downloader** app, type the code **7785890** and press **Go**. Or type the full address:
  ```
  https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix4/Dinbox-2.6.1-fix4.apk
  ```
* Installs on top of any older Dinbox Reborn and keeps the login. Coming from the official Dinbox: uninstall it first (you log in again). Going back to an older version: uninstall first.
* Turn on your TV's *Match frame rate* and *Surround sound* settings: see the [settings table](https://github.com/tassadaru/Dinbox-Reborn/blob/main/README.en.md#settings-on-your-tv-for-the-best-picture-and-sound).

SHA-256 of `Dinbox-2.6.1-fix4.apk`: `155902846cb2393db73e72f43a27cbaaa24adcd823e8bc95b409ebfa99cf3a88`

Full history: [CHANGELOG](https://github.com/tassadaru/Dinbox-Reborn/blob/main/CHANGELOG.md)

<!-- dinbox-reborn-update versionCode=2060104 sha256=155902846cb2393db73e72f43a27cbaaa24adcd823e8bc95b409ebfa99cf3a88 -->

---

## v2.6.1-fix3

**Dinbox Reborn 2.6.1-fix3: Playerul VLC și potrivirea ratei de cadre** · versionCode 2060103 · 1 dec. 2026 · stare: înlocuită de fix4 (televizorul rămânea la 60 Hz)

## Cod Downloader / Downloader code: **6545975**

**Limba / Language:** [Română](#ro-fix3) · [English](#en-fix3)

<a name="ro-fix3"></a>

## Română

> Există o versiune mai nouă: **[cea mai nouă versiune](https://github.com/tassadaru/Dinbox-Reborn/releases/latest)**. Această pagină rămâne, ca toate versiunile să poată fi descărcate în continuare.

Pe un Fire TV / Fire Stick sau Google TV / Android TV: deschide aplicația **Downloader**, tastează **6545975** și apasă **Go**, apoi **Install**.

### Nou în fix3
* **VLC este playerul implicit** (libVLC 3.0.15 inclus în Dinbox, cu decodare hardware; decodoarele VLC ca rezervă).
* **Potrivirea ratei de cadre:** 25/50 fps (PAL, SECAM) -> 50 Hz, 29,97/59,94 fps (NTSC) -> 59,94 Hz, 23,976/24 fps -> 24 Hz.
* Gata cu 23,976 Hz pe canalele PAL (venea de la indicația ExoPlayer din fix1/fix2).
* Problemă cunoscută: pe canalele live schimbarea nu se producea (rezolvat în fix4).

### Include și (tot ce au versiunile anterioare)
* fix2: **Reconectare automată:** după o întrerupere a rețelei imaginea revine singură, în loc să rămână neagră; rezolvată pierderea de fire de execuție la încărcare.
* fix1: **Rezolvarea scurgerii de memorie:** ExoPlayer în locul playerului încorporat în Android, care făcea ca `mediaserver` din Fire OS să crească ~9 MB/min până când Dinbox era oprit forțat.

### Instalare
* **E prima dată?** Urmează [ghidul pas cu pas pentru începători](https://github.com/tassadaru/Dinbox-Reborn/blob/main/installer/README.md) (Fire TV, Google TV / Android TV / Nvidia Shield sau un PC cu Windows).
* Pe televizor, în aplicația **Downloader**, tastează codul **6545975** și apasă **Go**. Sau tastează adresa completă:
  ```
  https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix3/Dinbox-2.6.1-fix3.apk
  ```
* Se instalează peste orice Dinbox Reborn mai vechi și păstrează autentificarea. Dacă vii de la Dinbox oficial: dezinstalează-l întâi (te autentifici din nou). Revenirea la o versiune mai veche: dezinstalează întâi.
* Activează pe televizor setările *Match frame rate* și *Surround sound*: vezi [tabelul de setări](https://github.com/tassadaru/Dinbox-Reborn/blob/main/README.md#setari).

SHA-256 pentru `Dinbox-2.6.1-fix3.apk`: `54ccbbbf68b2160cd4dab10124e0b1d570825ef5f8ce62d38ca1f4a1847a5958`

Istoricul complet: [Istoricul versiunilor](https://github.com/tassadaru/Dinbox-Reborn/blob/main/README.md#istoric)

---

<a name="en-fix3"></a>

## English

> A newer version is available: **[latest release](https://github.com/tassadaru/Dinbox-Reborn/releases/latest)**. This page is kept so every version stays downloadable.

**Dinbox Reborn 2.6.1-fix3: VLC player and frame-rate matching** · 1 Dec 2026 · status: superseded by fix4 (the TV stayed at 60 Hz)

On a Fire TV / Fire Stick or Google TV / Android TV: open the **Downloader** app, type **6545975** and press **Go**, then **Install**.

### New in fix3
* **VLC is the default player** (Dinbox's built-in libVLC 3.0.15 with hardware decoding; VLC's own decoders as backup).
* **Frame-rate matching:** 25/50 fps (PAL, SECAM) -> 50 Hz, 29.97/59.94 fps (NTSC) -> 59.94 Hz, 23.976/24 fps -> 24 Hz.
* No more 23.976 Hz on PAL channels (that came from ExoPlayer's hint in fix1/fix2).
* Known problem: on live channels the switch didn't happen (fixed in fix4).

### Also included (everything from the earlier versions)
* fix2: **Auto-reconnect:** after a network hiccup the picture comes back by itself instead of staying black; thread-leak fix while buffering.
* fix1: **Memory-leak fix:** ExoPlayer instead of Android's built-in player, which made Fire OS's `mediaserver` grow ~9 MB/min until Dinbox was killed.

### Install
* **New to this?** Follow the [step-by-step guide for beginners](https://github.com/tassadaru/Dinbox-Reborn/blob/main/installer/README.en.md) (Fire TV, Google TV / Android TV / Nvidia Shield, or a Windows PC).
* On the TV, in the **Downloader** app, type the code **6545975** and press **Go**. Or type the full address:
  ```
  https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix3/Dinbox-2.6.1-fix3.apk
  ```
* Installs on top of any older Dinbox Reborn and keeps the login. Coming from the official Dinbox: uninstall it first (you log in again). Going back to an older version: uninstall first.
* Turn on your TV's *Match frame rate* and *Surround sound* settings: see the [settings table](https://github.com/tassadaru/Dinbox-Reborn/blob/main/README.en.md#settings-on-your-tv-for-the-best-picture-and-sound).

SHA-256 of `Dinbox-2.6.1-fix3.apk`: `54ccbbbf68b2160cd4dab10124e0b1d570825ef5f8ce62d38ca1f4a1847a5958`

Full history: [CHANGELOG](https://github.com/tassadaru/Dinbox-Reborn/blob/main/CHANGELOG.md)

<!-- dinbox-reborn-update versionCode=2060103 sha256=54ccbbbf68b2160cd4dab10124e0b1d570825ef5f8ce62d38ca1f4a1847a5958 -->

---

## v2.6.1-fix2

**Dinbox Reborn 2.6.1-fix2: Reconectare automată** · versionCode 2060102 · 30 nov. 2026 · stare: versiunea de rezervă testată mult timp

## Cod Downloader / Downloader code: **4700553**

**Limba / Language:** [Română](#ro-fix2) · [English](#en-fix2)

<a name="ro-fix2"></a>

## Română

> Există o versiune mai nouă: **[cea mai nouă versiune](https://github.com/tassadaru/Dinbox-Reborn/releases/latest)**. Această pagină rămâne, ca toate versiunile să poată fi descărcate în continuare.

Pe un Fire TV / Fire Stick sau Google TV / Android TV: deschide aplicația **Downloader**, tastează **4700553** și apasă **Go**, apoi **Install**.

### Nou în fix2
* **Reconectare automată:** când un flux eșuează (cădere de rețea, server blocat, „behind live window”), aplicația se reconectează singură la același canal: până la 8 încercări în 5 minute (la 2, 4, 8, 16, 30 s distanță). Înainte, imaginea rămânea neagră până schimbai canalul.
* Erorile HTTP (de ex. 402, când expiră linkul unui flux) merg în continuare la portalul Dinbox, care cere un link nou în aproximativ 9 secunde.
* Rezolvată pierderea de fire de execuție (temporizatoare) în timpul încărcării (buffering).

### Include și (tot ce au versiunile anterioare)
* fix1: **Rezolvarea scurgerii de memorie:** ExoPlayer în locul playerului încorporat în Android, care făcea ca `mediaserver` din Fire OS să crească ~9 MB/min până când Dinbox era oprit forțat.

### Instalare
* **E prima dată?** Urmează [ghidul pas cu pas pentru începători](https://github.com/tassadaru/Dinbox-Reborn/blob/main/installer/README.md) (Fire TV, Google TV / Android TV / Nvidia Shield sau un PC cu Windows).
* Pe televizor, în aplicația **Downloader**, tastează codul **4700553** și apasă **Go**. Sau tastează adresa completă:
  ```
  https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix2/Dinbox-2.6.1-fix2.apk
  ```
* Se instalează peste orice Dinbox Reborn mai vechi și păstrează autentificarea. Dacă vii de la Dinbox oficial: dezinstalează-l întâi (te autentifici din nou). Revenirea la o versiune mai veche: dezinstalează întâi.
* Activează pe televizor setările *Match frame rate* și *Surround sound*: vezi [tabelul de setări](https://github.com/tassadaru/Dinbox-Reborn/blob/main/README.md#setari).

SHA-256 pentru `Dinbox-2.6.1-fix2.apk`: `91617b2cae0b304fc2d6230dd5d09b78fcbebbab1c9349427c60d78a1e94fab7`

Istoricul complet: [Istoricul versiunilor](https://github.com/tassadaru/Dinbox-Reborn/blob/main/README.md#istoric)

---

<a name="en-fix2"></a>

## English

> A newer version is available: **[latest release](https://github.com/tassadaru/Dinbox-Reborn/releases/latest)**. This page is kept so every version stays downloadable.

**Dinbox Reborn 2.6.1-fix2: Auto-reconnect** · 30 Nov 2026 · status: long-tested fallback

On a Fire TV / Fire Stick or Google TV / Android TV: open the **Downloader** app, type **4700553** and press **Go**, then **Install**.

### New in fix2
* **Auto-reconnect:** when a stream fails (network drop, stalled server, "behind live window"), the app reconnects to the same channel by itself: up to 8 tries in 5 minutes (2, 4, 8, 16, 30 s apart). Before, the picture stayed black until you changed channel.
* HTTP errors (e.g. 402 when a stream link expires) still go to the Dinbox portal, which fetches a fresh link in about 9 seconds.
* Fixed a timer-thread leak during buffering.

### Also included (everything from the earlier versions)
* fix1: **Memory-leak fix:** ExoPlayer instead of Android's built-in player, which made Fire OS's `mediaserver` grow ~9 MB/min until Dinbox was killed.

### Install
* **New to this?** Follow the [step-by-step guide for beginners](https://github.com/tassadaru/Dinbox-Reborn/blob/main/installer/README.en.md) (Fire TV, Google TV / Android TV / Nvidia Shield, or a Windows PC).
* On the TV, in the **Downloader** app, type the code **4700553** and press **Go**. Or type the full address:
  ```
  https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix2/Dinbox-2.6.1-fix2.apk
  ```
* Installs on top of any older Dinbox Reborn and keeps the login. Coming from the official Dinbox: uninstall it first (you log in again). Going back to an older version: uninstall first.
* Turn on your TV's *Match frame rate* and *Surround sound* settings: see the [settings table](https://github.com/tassadaru/Dinbox-Reborn/blob/main/README.en.md#settings-on-your-tv-for-the-best-picture-and-sound).

SHA-256 of `Dinbox-2.6.1-fix2.apk`: `91617b2cae0b304fc2d6230dd5d09b78fcbebbab1c9349427c60d78a1e94fab7`

Full history: [CHANGELOG](https://github.com/tassadaru/Dinbox-Reborn/blob/main/CHANGELOG.md)

<!-- dinbox-reborn-update versionCode=2060102 sha256=91617b2cae0b304fc2d6230dd5d09b78fcbebbab1c9349427c60d78a1e94fab7 -->

---

## fix1 (not published as a release)

* ExoPlayer is the default player, instead of Android's built-in player that made Fire OS's `mediaserver` grow ~9 MB a minute until Dinbox was killed. Measured over 2 hours on 3 devices: no leak.
