# Note de versiune / Release notes

Fiecare versiune are o secțiune în română și una în engleză. / Every release has a Romanian and an English section.

The text of every GitHub release, newest first. Each release lists **what is new in it and everything it includes from the earlier versions**, so the notes add up: the latest release describes the whole app.
Generated from one list by `scripts/release-notes.py`; one file per release is in [`docs/release-notes/`](release-notes/). To put them on the GitHub release pages, run [`scripts/Update-Release-Notes.bat`](../scripts/Update-Release-Notes.bat) (uses your own GitHub login), or open each release, click **Edit** and paste the text.

---

## v2.6.1-fix14

**Dinbox Reborn 2.6.1-fix14: Întreruperi ascunse și pe 4K, limba audio ținută minte pe fiecare canal** · versionCode 2060208 · 31 dec. 2026 · stare: cea mai nouă

## Cod Downloader / Downloader code: **8762180**

**Limba / Language:** [Română](#ro-fix14) · [English](#en-fix14)

<a name="ro-fix14"></a>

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

<a name="en-fix14"></a>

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

---

## v2.6.1-fix13

**Dinbox Reborn 2.6.1-fix13: Întreruperile furnizorului rămân ascunse** · versionCode 2060170 · 26 dec. 2026 · stare: versiunea anterioară

## Cod Downloader / Downloader code: **4476252**

**Limba / Language:** [Română](#ro-fix13) · [English](#en-fix13)

<a name="ro-fix13"></a>

## Română

> Există o versiune mai nouă: **[cea mai nouă versiune](https://github.com/tassadaru/Dinbox-Reborn/releases/latest)**. Această pagină rămâne, ca toate versiunile să poată fi descărcate în continuare.

Pe un Fire TV / Fire Stick sau Google TV / Android TV: deschide aplicația **Downloader**, tastează **4476252** și apasă **Go**, apoi **Install**.

### Nou în fix13

#### Întreruperi pe care nu le vezi

* **Varianta SD ține locul.** Când furnizorul refuză un canal HD, Dinbox continuă imediat cu același canal în SD, în aceeași imagine: fără mesaj, fără ecran negru, fără oprire. Canalul HD e lăsat în pace 35 de secunde, apoi Dinbox revine singur pe el. Observi cel mult o imagine mai puțin clară, timp de aproximativ un minut. Funcționează pe toate canalele HD care există și în SD în lista ta (de exemplu *Antena 1 HD* și *Antena 1*).
* **Un răspuns pierdut e cerut din nou.** Dacă adresa variantei SD nu vine, Dinbox o cere de până la 6 ori, la 1,5 secunde distanță, în timp ce imaginea rulează din rezervă.
* **Canalele fără variantă SD adună o rezervă** cât te uiți, rulând foarte puțin mai lent: 65 de secunde, suficient pentru majoritatea întreruperilor. Sunetul își păstrează tonul normal.

  | Canal | Rezervă | Cât de repede | Plină după |
  |---|---|---|---|
  | HD cu variantă SD (și sport) | aproximativ 20 s, de la pornire | viteză normală | imediat |
  | 4K | 65 s | cu 3% mai lent | aproximativ 25 de minute |
  | Sport fără variantă SD | 32 s; 62 s când e posibilă o întrerupere | cu 3% mai lent | aproximativ 7 minute (32 s) |
  | Restul | 65 s | cu 1% mai lent | aproximativ 75 de minute |

* **Sportul rămâne aproape de emisia reală.** Canalele de sport fără variantă SD țin o rezervă mică și o măresc doar în jumătatea de oră dinaintea unei întreruperi posibile. Apoi recuperează, rulând cu 3% mai repede.
* **Și căderile scurte de rețea.** Cât timp există secunde în rezervă, Dinbox cere un link nou în spatele imaginii care rulează. Imaginea înghețată cu mesajul din fix12 apare acum doar când rezerva s-a terminat.
* **HD-ul nu revine mai mult timp?** Dacă un canal HD se oprește de tot mai mult de 12 secunde, Dinbox te anunță, trece pe canalul SD, verifică HD-ul în fundal și te aduce înapoi după 3 verificări reușite. Dacă schimbi tu canalul, se oprește.
* **O imagine care stă pe loc** 5 secunde, deși există rezervă, face canalul să repornească singur.

#### Imagine

* **Reparat: imaginea se putea bloca de tot** pe canalele cu mai multe limbi audio, după o întrerupere sau o schimbare în transmisie. Era o greșeală de-a noastră din fix12.
* **Reparat: ultima imagine era ascunsă de un ecran negru.** În fix12, ecranul negru al aplicației stătea în fața imaginii păstrate, așa că vedeai adesea negru și un mesaj. Acum vezi imaginea.
* **Mai puțin negru la schimbarea canalului.** Pe canalele HD și SD, ultima imagine rămâne până e gata prima imagine a canalului nou. Canalul nou e și cerut cu 0,3 secunde mai repede.
* **Mai puține ecrane negre după pornire.** Televizorul trece pe rata de reîmprospătare folosită ultima dată încă din timpul încărcării, iar rata fiecărui canal e ținută minte, așa că schimbarea vine înaintea imaginii, nu după 4 secunde.
* **Fără imagine turtită** pentru o clipă când varianta SD ține locul și când revine HD-ul.

#### Canale și cont

* **7 canale care nu erau în nicio categorie** au acum una: *AMC*, *Diva*, *Film Cafe*, *Film Cafe HD*, *FILMBOX+love&crime* (Filme și seriale), *DW HD ENG* (Știri), *Maria TV* (Religie). Dacă furnizorul le pune singur undeva, alegerea lui are prioritate.
* **„A expirat cheia de autorizare”**: Dinbox apasă singur pe *Reîmprospătare*, o singură dată. Încă nu am văzut mesajul pe un televizor, deci partea asta nu e testată pe viu.

#### Cum a fost testată (Fire TV Stick 4K, Fire OS 8)

* **O noapte, 12 ore pe un canal HD, 6 întreruperi reale:** 5 complet ascunse. La a 6-a imaginea a stat 11 secunde, pentru că adresa variantei SD a venit prea târziu; de aceea e cerută acum de până la 6 ori.
* **Întreruperi simulate de 60 de secunde** pe 3 canale HD, și cu primele două răspunsuri pierdute: imaginea nu s-a oprit deloc.
* **15 minute de chinuit aplicația:** 139 de schimbări de canal la întâmplare în 95 de secunde, 37 de schimbări între canalele 4K în 100 de secunde, ecranul principal și înapoi, meniuri, porniri întrerupte: nicio cădere, niciun blocaj, iar memoria a revenit la normal.
* 4K la 50 de cadre pe secundă: aproximativ 1 cadru pierdut din 1.000. O înregistrare 4K, cu derulare, merge.

#### De știut

* **Puțin mai în urma emisiei reale.** Canalele HD cu variantă SD sunt cu aproximativ 25 de secunde în urmă (în fix12, cu aproximativ 18). Cu rezerva plină, celelalte canale sunt cu aproximativ 70 de secunde în urmă, iar sportul fără variantă SD cu aproximativ 38.
* **Canalele 4K nu au variantă SD.** O întrerupere în primele aproximativ 25 de minute oprește în continuare imaginea până la un minut; mesajul explică ce se întâmplă, iar canalul revine singur.
* **Un canal deschis chiar în timpul unei întreruperi** arată ecranul de eroare până se termină, apoi pornește singur.
* **A doua limbă audio:** varianta SD poate să nu o aibă, așa că imaginea se poate opri câteva secunde.
* **Dacă serverele furnizorului cad complet**, imaginea se oprește când se termină rezerva.
* **Filmele (VOD) nu au putut fi testate:** în ziua lansării, serverele de filme ale furnizorului răspundeau „404” la fiecare film încercat. fix13 așteaptă mai mult după ele decât înainte (10 secunde în loc de 8).
* Schimbările acestea au nevoie de Android 8 sau mai nou (Fire OS 7 sau 8). Dispozitivele mai vechi merg ca în fix12.
* Se actualizează singură din aplicație; autentificarea, setările și favoritele rămân.

### Include și (tot ce au versiunile anterioare)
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
* Pe televizor, în aplicația **Downloader**, tastează codul **4476252** și apasă **Go**. Sau tastează adresa completă:
  ```
  https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix13/Dinbox-2.6.1-fix13.apk
  ```
* Se instalează peste orice Dinbox Reborn mai vechi și păstrează autentificarea. Dacă vii de la Dinbox oficial: dezinstalează-l întâi (te autentifici din nou). Revenirea la o versiune mai veche: dezinstalează întâi.
* Rata de reîmprospătare o potrivește Dinbox singur. Pentru sunet surround, activează *Surround sound* pe televizor: vezi [setările](https://github.com/tassadaru/Dinbox-Reborn/blob/main/README.md#setari).

SHA-256 pentru `Dinbox-2.6.1-fix13.apk`: `1bf173a5bf70a5a787e4d809d2bfef25d33b47dca64e4889bbd761cfb1098490`

Istoricul complet: [Istoricul versiunilor](https://github.com/tassadaru/Dinbox-Reborn/blob/main/README.md#istoric)

---

<a name="en-fix13"></a>

## English

> A newer version is available: **[latest release](https://github.com/tassadaru/Dinbox-Reborn/releases/latest)**. This page is kept so every version stays downloadable.

**Dinbox Reborn 2.6.1-fix13: The provider's interruptions stay hidden** · 26 Dec 2026 · status: previous version

On a Fire TV / Fire Stick or Google TV / Android TV: open the **Downloader** app, type **4476252** and press **Go**, then **Install**.

### New in fix13

#### Interruptions you don't see

* **The SD version stands in.** When the provider refuses an HD channel, Dinbox carries on at once with the same channel in SD, inside the same picture: no message, no black screen, no stop. The HD channel is left alone for 35 seconds, then Dinbox goes back to it by itself. All you may notice is a softer picture for a minute or so. It works on every HD channel that also exists in SD in your list (*Antena 1 HD* and *Antena 1*, for example).
* **A missing answer is asked for again.** If the SD version's address doesn't arrive, Dinbox asks up to 6 times, 1.5 seconds apart, while the picture plays on from the reserve.
* **Channels without an SD version collect a reserve** while you watch, by playing very slightly slower: 65 seconds, enough for most interruptions. Sound keeps its normal pitch.

  | Channel | Reserve | How fast | Full after |
  |---|---|---|---|
  | HD with an SD version (also sport) | about 20 s, from the start | normal speed | at once |
  | 4K | 65 s | 3% slower | about 25 minutes |
  | Sport without an SD version | 32 s; 62 s when an interruption may be near | 3% slower | about 7 minutes (32 s) |
  | Everything else | 65 s | 1% slower | about 75 minutes |

* **Sport stays close to the real thing.** Sports channels without an SD version keep a small reserve and only build the big one in the half hour before an interruption is possible. Then they catch up again, 3% faster.
* **Short network drops too.** While there are seconds in reserve, Dinbox fetches a fresh link behind the playing picture. The frozen picture with the message from fix12 now appears only when the reserve has run out.
* **HD down for longer?** If an HD channel stops completely for more than 12 seconds, Dinbox tells you, changes to the SD channel, keeps checking HD in the background and brings you back after 3 good checks. Any channel change of yours ends it.
* **A picture that stands still** for 5 seconds although there is a reserve makes the channel restart by itself.

#### Picture

* **Fixed: the picture could freeze for good** on channels with several sound languages, after an interruption or a change in the stream. This was a bug of ours in fix12.
* **Fixed: the last picture was hidden behind a black screen.** In fix12 Dinbox's own black cover was in front of the kept picture, so you often saw black with a message. Now you see the picture.
* **Less black when you change channel.** On HD and SD channels the last picture stays until the new channel's first one is ready. The new channel is also asked for 0.3 seconds sooner.
* **Fewer black flashes after starting.** The TV is set to the refresh rate used last while Dinbox is still loading, and each channel's rate is remembered, so the switch comes before the picture instead of 4 seconds into it.
* **No squeezed picture** for a moment when the SD version takes over and gives back.

#### Channels and account

* **7 channels that were in no category** now have one: *AMC*, *Diva*, *Film Cafe*, *Film Cafe HD*, *FILMBOX+love&crime* (Filme și seriale), *DW HD ENG* (Știri), *Maria TV* (Religie). If the provider puts them somewhere itself, its choice wins.
* **"The authorization key has expired"**: Dinbox presses *Refresh* for you, once. We haven't seen this message on a TV yet, so this part is untested in real life.

#### How it was tested (Fire TV Stick 4K, Fire OS 8)

* **One night, 12 hours on one HD channel, 6 real interruptions:** 5 completely hidden. The 6th froze the picture for 11 seconds because the SD version's address came too late; that is why it is now asked for up to 6 times.
* **Staged 60-second interruptions** on 3 HD channels, also with the first two answers lost: the picture never stopped.
* **15 minutes of abuse:** 139 random channel presses in 95 seconds, 37 changes between 4K channels in 100 seconds, home screen and back, menus, starts cut short: no crash, no freeze, memory back to normal afterwards.
* 4K at 50 frames per second: about 1 frame in 1,000 dropped. A 4K recording with skipping works.

#### Good to know

* **A little further behind the real broadcast.** HD channels with an SD version are about 25 seconds behind (about 18 in fix12). With a full reserve, other channels are about 70 seconds behind, and sport without an SD version about 38.
* **4K channels have no SD version.** An interruption in the first 25 minutes or so still stops the picture for up to a minute; the message explains it and the channel comes back by itself.
* **A channel opened during an interruption** shows the error screen until it is over, then starts by itself.
* **Second sound language:** the SD version may not have it, so the picture can stop for a few seconds.
* **If the provider's servers are down altogether**, the picture stops when the reserve is used up.
* **Films (VOD) could not be tested:** on the release day the provider's film servers answered "404 not found" for every film we tried. fix13 waits longer for them than before (10 seconds instead of 8).
* These changes need Android 8 or newer (Fire OS 7 or 8). Older devices keep working as in fix12.
* Updates itself from the app; login, settings and favourites stay.

### Also included (everything from the earlier versions)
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
* On the TV, in the **Downloader** app, type the code **4476252** and press **Go**. Or type the full address:
  ```
  https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix13/Dinbox-2.6.1-fix13.apk
  ```
* Installs on top of any older Dinbox Reborn and keeps the login. Coming from the official Dinbox: uninstall it first (you log in again). Going back to an older version: uninstall first.
* Dinbox matches the refresh rate by itself. For surround sound, turn on your TV's *Surround sound* setting: see the [settings](https://github.com/tassadaru/Dinbox-Reborn/blob/main/README.en.md#settings-on-your-tv-for-the-best-picture-and-sound).

SHA-256 of `Dinbox-2.6.1-fix13.apk`: `1bf173a5bf70a5a787e4d809d2bfef25d33b47dca64e4889bbd761cfb1098490`

Full history: [CHANGELOG](https://github.com/tassadaru/Dinbox-Reborn/blob/main/CHANGELOG.md)

<!-- dinbox-reborn-update versionCode=2060170 sha256=1bf173a5bf70a5a787e4d809d2bfef25d33b47dca64e4889bbd761cfb1098490 -->

---

## v2.6.1-fix12

**Dinbox Reborn 2.6.1-fix12: Playere noi, cea mai bună calitate, fără sacadări, fără ecran negru** · versionCode 2060128 · 15 dec. 2026 · stare: testată pe Fire OS 8

## Cod Downloader / Downloader code: **4686929**

**Limba / Language:** [Română](#ro-fix12) · [English](#en-fix12)

<a name="ro-fix12"></a>

## Română

> Există o versiune mai nouă: **[cea mai nouă versiune](https://github.com/tassadaru/Dinbox-Reborn/releases/latest)**. Această pagină rămâne, ca toate versiunile să poată fi descărcate în continuare.

Pe un Fire TV / Fire Stick sau Google TV / Android TV: deschide aplicația **Downloader**, tastează **4686929** și apasă **Go**, apoi **Install**.

### Nou în fix12
* **4K fluid.** Canalele 4K nu mai sacadează pe televizoarele Fire TV (văzut pe un Toshiba). Ca să păstreze ultima imagine pentru o întrerupere, Dinbox copia imaginea la fiecare 2 secunde; pe aceste televizoare copia oprea imaginea 4K cam o secundă. Acum imaginea 4K nu mai e copiată cât rulează, ci doar când se oprește, așa că imaginea înghețată merge în continuare. HD-ul nu era afectat.
* **Cea mai bună calitate.** Canalele și filmele pornesc direct la cea mai bună calitate pe care o poate reda dispozitivul; înainte, playerul putea porni de jos și filmele arătau mult mai slab. Valorile greșite de cadre pe secundă trimise de unii furnizori (de exemplu 90000) sunt ignorate. Și VLC alege mereu cea mai bună calitate.
* **Cea mai bună rezoluție.** Dintre modurile de afișare cu rata exactă a canalului, Dinbox alege rezoluția cea mai bună (de exemplu 4K în loc de 1080p).
* **Fără sacadări.** Dinbox măsoară rata reală a fiecărui canal și film și trece televizorul pe rata exactă: deosebește 23,976 de 24, 29,97 de 30 și 59,94 de 60. Așa dispar sacadările de pe Nvidia Shield, Xiaomi Mi Box S, Google TV Streamer și alte boxe Android TV. Nu trebuie să setezi nimic pe televizor. Pe Fire TV, filmele (23,976 / 24 Hz) au nevoie și de setarea Fire OS *Match Original Frame Rate*; fără ea rulează la 59,94 Hz.
* **Playere noi.** ExoPlayer de ultimă generație (Media3 1.11.1) pe Android 8 și mai nou (Fire OS 7/8, boxe Android TV), în locul celui din 2021, și VLC 3.0.25 (pachetul oficial VideoLAN) în loc de 3.0.15, ca rezervă pentru canalele pe care ExoPlayer nu le poate reda. Toate reparațiile anterioare rămân. Dispozitivele mai vechi păstrează vechiul ExoPlayer.
* **Filmele (VOD) merg.** Prima variantă fix12 nu putea reda filmele; aceasta o repară.
* **Fără ecran negru.** Când un canal care rula se oprește (furnizorul întrerupe transmisia pentru câteva clipe, legătura cade sau imaginea se blochează mai mult de 6 secunde), ultima imagine rămâne pe ecran.
* **Un mesaj clar în mijlocul ecranului**, în română și engleză, spune ce s-a întâmplat și arată reîncercările, de ex. *Imaginea s-a oprit. Furnizorul a întrerupt transmisia pentru câteva clipe. Reconectez… încercarea 3 din 20 · următoarea în 2 s*.
* **Revine mai repede.** Dinbox cere imediat furnizorului un link nou pentru canal, apoi la fiecare 3 secunde, cel mult un minut. Când merge: *Transmisia a revenit*. După un minut, mesajul îți propune alt canal. Schimbarea canalului oprește reîncercările.
* **Aplicație mai mică:** 53 MB în loc de 85 MB (doar variantele ARM, folosite de toate Fire TV-urile și boxele Android TV).
* Se actualizează singură din aplicație (cine are o variantă fix12 mai veche o primește pe aceasta); autentificarea, setările și favoritele rămân.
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
* Rata de reîmprospătare o potrivește Dinbox singur. Pentru sunet surround, activează *Surround sound* pe televizor: vezi [setările](https://github.com/tassadaru/Dinbox-Reborn/blob/main/README.md#setari).

SHA-256 pentru `Dinbox-2.6.1-fix12.apk`: `a76cd263fade863ca5b7ff3a27d57d4446fe8276f3d01d9239d471f1a5e5f8c2`

Istoricul complet: [Istoricul versiunilor](https://github.com/tassadaru/Dinbox-Reborn/blob/main/README.md#istoric)

---

<a name="en-fix12"></a>

## English

> A newer version is available: **[latest release](https://github.com/tassadaru/Dinbox-Reborn/releases/latest)**. This page is kept so every version stays downloadable.

**Dinbox Reborn 2.6.1-fix12: New players, best quality, no stutter, no black screen** · 15 Dec 2026 · status: tested on Fire OS 8

On a Fire TV / Fire Stick or Google TV / Android TV: open the **Downloader** app, type **4686929** and press **Go**, then **Install**.

### New in fix12
* **Smooth 4K.** 4K channels no longer stutter on Fire TV smart TVs (seen on a Toshiba). To keep the last picture for an outage, Dinbox copied the picture every 2 seconds; on these TVs that copy paused 4K video for about a second. Now 4K is not copied while it plays, only when the picture stops, so the frozen picture still works. HD was not affected.
* **Best quality.** Channels and films start straight at the highest quality your device can play; before, the player could start low and films looked much worse. Wrong frame rates some providers send (e.g. 90000) are ignored. VLC also always takes the best quality.
* **Best resolution.** Among the display modes with the channel's exact rate, Dinbox picks the best resolution (for example 4K rather than 1080p).
* **No stutter.** Dinbox measures each channel's and film's real frame rate and switches the TV to the exact rate: it tells 23.976 from 24, 29.97 from 30 and 59.94 from 60. That fixes the stutter on Nvidia Shield, Xiaomi Mi Box S, Google TV Streamer and other Android TV boxes. Nothing to set on the TV. On Fire TV, films (23.976 / 24 Hz) also need Fire OS's own *Match Original Frame Rate* setting; without it they play at 59.94 Hz.
* **New players.** The current ExoPlayer (Media3 1.11.1) on Android 8 and newer (Fire OS 7/8, Android TV boxes) instead of the 2021 ExoPlayer, and VLC 3.0.25 (VideoLAN's official package) instead of 3.0.15 as the fallback for channels ExoPlayer can't play. Every earlier fix stays. Older devices keep the old ExoPlayer.
* **Films (VOD) play.** The first fix12 build couldn't play films; this build fixes it.
* **No black screen.** When a channel that was playing stops (the provider briefly interrupts the broadcast, the connection drops, or the picture is stuck for more than 6 seconds), the last picture stays on screen.
* **A clear message in the middle of the screen**, in Romanian and English, says what happened and shows the retries, e.g. *The picture paused. The TV provider briefly interrupted the broadcast. Reconnecting… attempt 3 of 20 · next in 2 s*.
* **Back faster.** Dinbox asks the provider for a fresh link for the channel at once, then every 3 seconds for up to a minute. When it works: *The broadcast is back*. After a minute, the message suggests another channel. Changing the channel stops the retries.
* **Smaller app:** 53 MB instead of 85 MB (only the ARM versions, used by every Fire TV and Android TV box).
* Updates itself from the app (anyone on an earlier fix12 build is offered this one); your login, settings and favourites stay.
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
* Dinbox matches the refresh rate by itself. For surround sound, turn on your TV's *Surround sound* setting: see the [settings](https://github.com/tassadaru/Dinbox-Reborn/blob/main/README.en.md#settings-on-your-tv-for-the-best-picture-and-sound).

SHA-256 of `Dinbox-2.6.1-fix12.apk`: `a76cd263fade863ca5b7ff3a27d57d4446fe8276f3d01d9239d471f1a5e5f8c2`

Full history: [CHANGELOG](https://github.com/tassadaru/Dinbox-Reborn/blob/main/CHANGELOG.md)

<!-- dinbox-reborn-update versionCode=2060128 sha256=a76cd263fade863ca5b7ff3a27d57d4446fe8276f3d01d9239d471f1a5e5f8c2 -->

---

## v2.6.1-fix11

**Dinbox Reborn 2.6.1-fix11: Favorite pe televizor, OK ținut apăsat pentru a adăuga sau elimina, ordinea ta** · versionCode 2060122 · 11 dec. 2026 · stare: testată pe Fire OS 8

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

**Dinbox Reborn 2.6.1-fix11: Favourites on the TV, hold OK to add or remove, your own order** · 11 Dec 2026 · status: tested on Fire OS 8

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
