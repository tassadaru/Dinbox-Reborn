**Dinbox Reborn 2.6.1-fix14: Întreruperi ascunse și pe 4K, limba audio ținută minte pe fiecare canal** · versionCode 2060208 · 31 dec. 2026 · stare: cea mai nouă

## Cod Downloader / Downloader code: **8762180**

**Limba / Language:** [Română](#ro) · [English](#en)

<a name="ro"></a>

## Română

Pe un Fire TV / Fire Stick sau Google TV / Android TV: deschide aplicația **Downloader**, tastează **8762180** și apasă **Go**, apoi **Install**.

### Nou în fix14

#### Întreruperi pe care nu le vezi

* **Acum și pe canalele 4K.** Furnizorul oprește fiecare canal pentru aproximativ un minut, la vreo 2 ore după ce l-ai deschis. Dacă un canal HD din aceeași familie are în ghidul TV același program (de exemplu *Eurosport 1 HD* pentru *Eurosport 4K*), el ține acum locul canalului 4K, de obicei mai puțin de un minut.
* **Programul continuă din același moment.** Cele două canale nu merg la aceeași secundă, așa că înainte se repetau sau lipseau bucăți, pe unele canale până la 30 de secunde. Acum Dinbox compară sunetul celor două și le leagă acolo unde se potrivesc. De obicei se pierde sau se repetă mai puțin de o secundă.
* **Variante SD care vin cu întârziere.** Pe unele canale (de exemplu *TVR 1 HD*), varianta SD e cu aproximativ 15 secunde în urmă. Dinbox adună acum acolo o rezervă puțin mai mare și o așteaptă, așa că nici schimbarea aceasta nu se mai vede.
* **Când niciun canal nu poate ține locul** (de exemplu *Digi 4K*): Dinbox lasă canalul în pace o vreme, încarcă alt canal în fundal, apoi cere un link nou. Dacă rezerva e plină, imaginea merge mai departe fără oprire; se sar aproximativ 18 secunde din program.
* **Reparat: Eurosport 4K nu avea nicio protecție în fix13.** Linkul lui funcționează altfel decât celelalte și ne-a scăpat.
* **Reparat: imaginea se putea bloca dacă ascultai a doua limbă** (de exemplu engleza pe *Eurosport 4K*), pentru că un canal care ține locul are adesea o singură limbă. Acum imaginea merge mai departe: sunetul poate fi în română aproximativ 40 de secunde, apoi revine limba ta.

#### Mai puține opriri

* **Un canal care se blochează la furnizor** fără nicio eroare: Dinbox observă după 13 secunde, cât imaginea încă rulează din rezervă, și cere un link nou sau trece pe canalul care îi poate ține locul.
* **O bucată de transmisie care se încarcă prea greu** e cerută din nou după 8 secunde. Bucățile șterse deja de furnizor sunt sărite, în loc să oprească imaginea.

#### Sunet

* **Fiecare canal își ține minte pista audio.** Înainte, dacă alegeai engleza pe Eurosport, se schimbau și celelalte canale. Un canal pe care nu l-ai deschis niciodată pornește în limba folosită de cele mai multe canale ale tale; filmele au o singură alegere comună.

#### Pauză și derulare

* **Nou: „De la început” și „Înapoi la live”.** Când te uiți pe tot ecranul la un canal cu înregistrări, ține apăsat **OK**: pornești programul de la început sau revii la transmisia live.
* **După pauză, continui exact de la imaginea la care ai oprit.** Înainte se putea sări o parte din program.
* **Reparat: derularea înapoi sărea prea mult** (o dată, 79 de minute) sau răspundea cu *Backend request error*. Aplicația originală lua alt program drept cel difuzat acum.
* **Înregistrările programelor încă în desfășurare merg mai departe**, nu se mai opresc unde se termina înregistrarea când ai deschis-o. La final, programul următor pornește singur.

#### Cum a fost testată (Fire TV Stick 4K, Fire OS 8)

* **9 întreruperi reale în două zile, dintre care 7 ascunse.** Celelalte două au fost pe canale 4K cărora nimic nu le putea ține locul: imaginea a stat pe loc 29, respectiv 4 secunde. Partea aceasta a fost apoi îmbunătățită, iar următoarele două întreruperi de același fel au fost ascunse.
* **Întreruperi simulate de 60 de secunde** pe 9 canale HD și pe *Eurosport 4K*: cu rezerva pregătită, sub o secundă pierdută sau repetată pe fiecare.
* **Sunetul a fost înregistrat și verificat:** fără goluri la schimbări, iar imaginea și sunetul rămân împreună.
* Pauza, derularea, înregistrările, favoritele, schimbările rapide de canal și un film: toate au mers.

#### De știut

* **Rezerva are nevoie de timp.** Fără un canal care să țină locul, aproximativ 25 de minute pe 4K și până la 75 pe celelalte canale; cu o variantă SD întârziată, între 10 și 25 de minute. O întrerupere venită mai devreme poate opri în continuare imaginea sau poate repeta câteva secunde.
* **Canalele cu variantă SD întârziată** merg cu aproximativ 10 secunde mai în urma emisiei reale decât celelalte canale HD.
* **Fără ghid TV, nimic nu ține locul unui canal 4K.** *Digi 4K* nu are ghid, deci niciun canal nu îi poate ține locul, iar pauza nu merge acolo. Dacă ghidul furnizorului e greșit, canalul HD poate arăta pentru scurt timp alt program.
* **Testată până acum pe un singur dispozitiv**, un Fire TV Stick 4K. Dacă pe al tău ceva nu arată bine, te rog spune-ne; fix13 rămâne disponibilă.
* Schimbările acestea au nevoie de Android 8 sau mai nou (Fire OS 7 sau 8). Dispozitivele mai vechi merg ca în fix12.
* Se actualizează singură din aplicație; autentificarea, setările și favoritele rămân.

### Include și (tot ce au versiunile anterioare)
* fix13: **Întreruperile furnizorului rămân ascunse** (varianta SD ține locul canalului HD fără oprire; rezervă de până la 65 de secunde pe celelalte canale), imaginea nu se mai blochează de tot, ultima imagine chiar rămâne, mai puțin ecran negru, încă 7 canale în categorii
* fix12: **Playere noi** (ExoPlayer Media3 1.11.1 pe Android 8+, VLC 3.0.25 ca rezervă), **cea mai bună calitate** și **cea mai bună rezoluție**, **fără sacadări** (rata exactă: 23,976 nu e 24), filmele merg și **fără ecran negru** când transmisia se oprește (imaginea rămâne, un mesaj clar, link nou imediat)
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
* Pe televizor, în aplicația **Downloader**, tastează codul **8762180** și apasă **Go**. Sau tastează adresa completă:
  ```
  https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix14/Dinbox-2.6.1-fix14.apk
  ```
* Se instalează peste orice Dinbox Reborn mai vechi și păstrează autentificarea. Dacă vii de la Dinbox oficial: dezinstalează-l întâi (te autentifici din nou). Revenirea la o versiune mai veche: dezinstalează întâi.
* Rata de reîmprospătare o potrivește Dinbox singur. Pentru sunet surround, activează *Surround sound* pe televizor: vezi [setările](https://github.com/tassadaru/Dinbox-Reborn/blob/main/README.md#setari).

SHA-256 pentru `Dinbox-2.6.1-fix14.apk`: `e6e42000940277b389f8edd6340fc7ae0c74baf01cf6d75ad2e6384c51006169`

Istoricul complet: [Istoricul versiunilor](https://github.com/tassadaru/Dinbox-Reborn/blob/main/README.md#istoric)

---

<a name="en"></a>

## English

**Dinbox Reborn 2.6.1-fix14: Hidden interruptions on 4K too, audio remembered for every channel** · 31 Dec 2026 · status: latest

On a Fire TV / Fire Stick or Google TV / Android TV: open the **Downloader** app, type **8762180** and press **Go**, then **Install**.

### New in fix14

#### Interruptions you don't see

* **4K channels too.** The provider cuts every channel off for up to a minute or so, about 2 hours after you opened it. If an HD channel of the same brand shows the same programme according to the TV guide (*Eurosport 1 HD* for *Eurosport 4K*, for example), it now stands in for the 4K channel, usually for less than a minute.
* **The programme goes on at the same moment.** The two channels don't run at the same time, so parts used to repeat or go missing, up to 30 seconds on some channels. Now Dinbox compares the sound of the two and joins them where they match. Usually less than a second is skipped or repeated.
* **SD versions that run late.** On some channels (*TVR 1 HD*, for example) the SD version is about 15 seconds behind. Dinbox now builds a slightly bigger reserve there and waits for it, so this change stays hidden too.
* **When no channel can stand in** (*Digi 4K*, for example): Dinbox leaves the channel alone for a while, loads another one in the background and then asks for a new link. If the reserve is full, the picture plays on without stopping; about 18 seconds of the programme are skipped.
* **Fixed: Eurosport 4K had no protection in fix13.** Its link works differently from the others and we had missed that.
* **Fixed: the picture could freeze if you were listening to a second language** (English on *Eurosport 4K*, for example), because the channel standing in often has only one. Now the picture plays on: the sound may be Romanian for about 40 seconds, then your language is back.

#### Fewer stops

* **A channel that gets stuck at the provider** without any error: Dinbox notices after 13 seconds, while the picture still plays from the reserve, and gets a new link or the channel that can stand in.
* **A piece of video that loads too slowly** is asked for again after 8 seconds. Pieces the provider has already deleted are skipped instead of stopping the picture.

#### Sound

* **Every channel remembers its own audio track.** Before, choosing English on Eurosport also changed your other channels. A channel you have never opened starts in the language most of your channels use; films keep one common choice.

#### Pause and rewind

* **New: "From the beginning" and "Back to live".** While you watch a channel with recordings in full screen, hold **OK**: start the programme from its beginning, or go back to live.
* **Resume goes on from the picture you paused on.** Before, part of the programme could be skipped.
* **Fixed: Rewind jumping too far** (once it was 79 minutes) or answering *Backend request error*. The original app took the wrong programme as the one on air.
* **Recordings of programmes still on air keep going** instead of stopping where the recording ended when you opened it. At the end, the next programme starts by itself.

#### How it was tested (Fire TV Stick 4K, Fire OS 8)

* **9 real interruptions in two days, 7 of them hidden.** The other two were on 4K channels with nothing to stand in: the picture stood still for 29 and 4 seconds. That was then improved, and the next two interruptions of this kind were hidden.
* **Staged 60-second interruptions** on 9 HD channels and *Eurosport 4K*: with the reserve ready, less than a second skipped or repeated on each.
* **The sound was recorded and checked:** no gaps at the changes, and picture and sound stay together.
* Pause, rewind, recordings, favourites, fast channel changes and a film: all worked.

#### Good to know

* **The reserve needs time.** Without a channel to stand in, about 25 minutes on 4K and up to 75 on other channels; with a late SD version, 10 to 25 minutes. An interruption before that can still stop the picture or repeat a few seconds.
* **Channels with a late SD version** play about 10 seconds further behind the real broadcast than the other HD channels.
* **No TV guide, no stand-in on 4K.** *Digi 4K* has no guide, so nothing can stand in, and pause doesn't work there. If the provider's guide is wrong, the HD channel may show another programme for a moment.
* **Tested on one device so far**, a Fire TV Stick 4K. If something looks wrong on yours, please report it; fix13 stays available.
* These changes need Android 8 or newer (Fire OS 7 or 8). Older devices keep working as in fix12.
* Updates itself from the app; login, settings and favourites stay.

### Also included (everything from the earlier versions)
* fix13: **The provider's interruptions stay hidden** (the SD version stands in for the HD channel without a stop; a reserve of up to 65 seconds on the other channels), no more picture frozen for good, the last picture really stays, less black screen, 7 more channels in the categories
* fix12: **New players** (ExoPlayer Media3 1.11.1 on Android 8+, VLC 3.0.25 as fallback), **best quality** and **best resolution**, **no stutter** (exact rate: 23.976 is not 24), films play, and **no black screen** when the broadcast stops (the picture stays, a clear message, a fresh link at once)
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
* On the TV, in the **Downloader** app, type the code **8762180** and press **Go**. Or type the full address:
  ```
  https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix14/Dinbox-2.6.1-fix14.apk
  ```
* Installs on top of any older Dinbox Reborn and keeps the login. Coming from the official Dinbox: uninstall it first (you log in again). Going back to an older version: uninstall first.
* Dinbox matches the refresh rate by itself. For surround sound, turn on your TV's *Surround sound* setting: see the [settings](https://github.com/tassadaru/Dinbox-Reborn/blob/main/README.en.md#settings-on-your-tv-for-the-best-picture-and-sound).

SHA-256 of `Dinbox-2.6.1-fix14.apk`: `e6e42000940277b389f8edd6340fc7ae0c74baf01cf6d75ad2e6384c51006169`

Full history: [CHANGELOG](https://github.com/tassadaru/Dinbox-Reborn/blob/main/CHANGELOG.md)

<!-- dinbox-reborn-update versionCode=2060208 sha256=e6e42000940277b389f8edd6340fc7ae0c74baf01cf6d75ad2e6384c51006169 -->
