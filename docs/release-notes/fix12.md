**Dinbox Reborn 2.6.1-fix12: Playere noi, cea mai bună calitate, fără sacadări, fără ecran negru** · versionCode 2060128 · 15 dec. 2026 · stare: testată pe Fire OS 8

## Cod Downloader / Downloader code: **4686929**

**Limba / Language:** [Română](#ro) · [English](#en)

<a name="ro"></a>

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

<a name="en"></a>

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
