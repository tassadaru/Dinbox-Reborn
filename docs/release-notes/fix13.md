**Dinbox Reborn 2.6.1-fix13: Întreruperile furnizorului rămân ascunse** · versionCode 2060170 · 26 dec. 2026 · stare: versiunea anterioară

## Cod Downloader / Downloader code: **4476252**

**Limba / Language:** [Română](#ro) · [English](#en)

<a name="ro"></a>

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

<a name="en"></a>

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
