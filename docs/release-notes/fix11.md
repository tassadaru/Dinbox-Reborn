**Dinbox Reborn 2.6.1-fix11: Favorite pe televizor, OK ținut apăsat pentru a adăuga sau elimina, ordinea ta** · versionCode 2060122 · 11 dec. 2026 · stare: versiunea anterioară (stabilă); testată pe Fire OS 8

## Cod Downloader / Downloader code: **9482754**

**Limba / Language:** [Română](#ro) · [English](#en)

<a name="ro"></a>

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

<a name="en"></a>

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
