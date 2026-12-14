**Dinbox Reborn 2.6.1-fix12: Imaginea rămâne pe ecran când transmisia se oprește, reconectare mai rapidă** · versionCode 2060124 · 13 dec. 2026 · stare: cea mai nouă

**Limba / Language:** [Română](#ro) · [English](#en)

<a name="ro"></a>

## Română

### Nou în fix12
* **Imaginea rămâne pe ecran.** Când un canal care rula se oprește (furnizorul întrerupe transmisia pentru câteva clipe, legătura cade sau imaginea se blochează mai mult de 6 secunde), ultima imagine rămâne în loc de un ecran negru.
* **Un mesaj clar în mijlocul ecranului**, în română și engleză, pe înțelesul tuturor, spune ce s-a întâmplat și arată reîncercările, de ex. *Imaginea s-a oprit. Furnizorul a întrerupt transmisia pentru câteva clipe. Reconectez… încercarea 3 din 20 · următoarea în 2 s*. Dacă imaginea doar întârzie (între 2 și 6 secunde), spune că așteaptă semnalul.
* **Reconectare mai rapidă:** Dinbox cere imediat furnizorului un link nou pentru canal (înainte, portalul aștepta cam 5–15 secunde), apoi la fiecare 3 secunde, timp de cel mult un minut. Când merge: *Transmisia a revenit*. După un minut fără succes, mesajul îți propune alt canal, iar portalul furnizorului preia, ca înainte.
* Schimbarea canalului sau ieșirea din player oprește reîncercările.
* Mesajele pentru un canal care trimite un flux gol (din fix11) sunt acum și în engleză.
* **Fără sacadări pe Nvidia Shield, Xiaomi Mi Box S, Google TV Streamer și alte boxe Android TV:** Dinbox nu mai schimbă singur rata de reîmprospătare acolo; decide setarea boxei (o boxă setată fix pe 50 Hz rămâne la 50 Hz, ca playerul nativ). Pe Fire TV potrivirea rămâne și acum deosebește exact 23,976 de 24 și 29,97 de 30 cadre/s (măsurate din marcajele de timp ale cadrelor).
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
* Pe televizor, în aplicația **Downloader**, tastează:
  ```
  https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix12/Dinbox-2.6.1-fix12.apk
  ```
* Se instalează peste orice Dinbox Reborn mai vechi și păstrează autentificarea. Dacă vii de la Dinbox oficial: dezinstalează-l întâi (te autentifici din nou). Revenirea la o versiune mai veche: dezinstalează întâi.
* Activează pe televizor setările *Match frame rate* și *Surround sound*: vezi [tabelul de setări](https://github.com/tassadaru/Dinbox-Reborn/blob/main/README.md#setari).

SHA-256 pentru `Dinbox-2.6.1-fix12.apk`: `1443c2f39b97b165acb07f310f142a72906903e7fbb5d3242bc2e792ada5e4b9`

Istoricul complet: [Istoricul versiunilor](https://github.com/tassadaru/Dinbox-Reborn/blob/main/README.md#istoric)

---

<a name="en"></a>

## English

**Dinbox Reborn 2.6.1-fix12: The picture stays on screen when the stream stops, faster reconnect** · 13 Dec 2026 · status: latest

### New in fix12
* **The picture stays on screen.** When a channel that was playing stops (the provider briefly interrupts the broadcast, the connection drops, or the picture is stuck for more than 6 seconds), the last picture stays instead of a black screen.
* **A clear message in the middle of the screen**, in Romanian and English and in plain words, says what happened and shows the retries, e.g. *The picture paused. The TV provider briefly interrupted the broadcast. Reconnecting… attempt 3 of 20 · next in 2 s*. If the picture is only late (2 to 6 seconds), it says it is waiting for the signal.
* **Faster reconnect:** Dinbox asks the provider for a fresh link for the channel at once (before, the portal waited about 5 to 15 seconds), then every 3 seconds for up to a minute. When it works: *The broadcast is back*. After a minute without success, the message suggests another channel and the provider's portal takes over, as before.
* Changing the channel or leaving the player stops the retries.
* The messages for a channel that sends an empty stream (from fix11) are now in English too.
* **No more stutter on Nvidia Shield, Xiaomi Mi Box S, Google TV Streamer and other Android TV boxes:** Dinbox no longer changes the refresh rate there by itself; the box's own setting decides (a box set to a fixed 50 Hz stays at 50 Hz, like the native player). On Fire TV the matching stays and now tells 23.976 from 24 and 29.97 from 30 frames per second exactly (measured from the frames' timestamps).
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
* On the TV, in the **Downloader** app, type:
  ```
  https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix12/Dinbox-2.6.1-fix12.apk
  ```
* Installs on top of any older Dinbox Reborn and keeps the login. Coming from the official Dinbox: uninstall it first (you log in again). Going back to an older version: uninstall first.
* Turn on your TV's *Match frame rate* and *Surround sound* settings: see the [settings table](https://github.com/tassadaru/Dinbox-Reborn/blob/main/README.en.md#settings-on-your-tv-for-the-best-picture-and-sound).

SHA-256 of `Dinbox-2.6.1-fix12.apk`: `1443c2f39b97b165acb07f310f142a72906903e7fbb5d3242bc2e792ada5e4b9`

Full history: [CHANGELOG](https://github.com/tassadaru/Dinbox-Reborn/blob/main/CHANGELOG.md)

<!-- dinbox-reborn-update versionCode=2060124 sha256=1443c2f39b97b165acb07f310f142a72906903e7fbb5d3242bc2e792ada5e4b9 -->
