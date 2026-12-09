**Dinbox Reborn 2.6.1-fix2: Reconectare automată** · versionCode 2060102 · 30 nov. 2026 · stare: versiunea de rezervă testată mult timp

## Cod Downloader / Downloader code: **4700553**

**Limba / Language:** [Română](#ro) · [English](#en)

<a name="ro"></a>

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

<a name="en"></a>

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
