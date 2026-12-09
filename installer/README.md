**Română** · [English](README.en.md)

# Cum instalezi Dinbox Reborn: ghid pas cu pas pentru începători

Acest ghid instalează **Dinbox Reborn** (Dinbox 2.6.1-fix11-beta, cea mai nouă versiune) pe:

* un **Fire TV Stick**, **Fire TV Cube** sau un **televizor Fire TV** de la Amazon (Toshiba, Insignia, Omni, ...), sau
* un dispozitiv **Google TV / Android TV**: Chromecast cu Google TV, Google TV Streamer, **Nvidia
  Shield**, televizoare Android Sony / Philips / TCL / Hisense, box-uri Android TV.

Nu ai nevoie de cunoștințe tehnice; urmează pașii în ordine. Cuvintele pe care poate nu le cunoști
sunt explicate în [micul dicționar](#dictionar) de la final.

**Despre numele meniurilor:** sunt scrise în engleză, exact cum apar pe Fire TV (Fire TV nu are
meniuri în limba română). Pe un televizor Google TV / Android TV setat în română, caută echivalentul
(de exemplu *Settings* = *Setări*, *Apps* = *Aplicații*). Butoanele și mesajele aplicației
Downloader și ale programului de instalare de pe PC sunt tot în engleză.

## Ce cale aleg?

| Ai... | Folosește |
|---|---|
| Un Fire TV (stick, cube sau televizor) și doar telecomanda | **[Calea A](#calea-a)**, cam 10 minute |
| Un Google TV / Android TV / Nvidia Shield și doar telecomanda | **[Calea B](#calea-b)**, cam 10 minute |
| Un PC cu Windows în aceeași rețea Wi-Fi, sau mai multe televizoare de făcut | **[Calea C](#calea-c)**, cam 15 minute (merge pentru ambele tipuri de televizor) |
| Deja Dinbox Reborn și vrei versiunea nouă | **[Actualizare](#actualizare)**, cam 3 minute |

---

<a name="inainte-de-a-incepe"></a>
## Înainte de a începe: citește asta

**Vei avea nevoie de datele de autentificare Dinbox** (utilizator și parolă, sau ce folosești de
obicei ca să intri în Dinbox).

* Această versiune e semnată altfel decât Dinbox oficial. Așa că **dacă Dinbox oficial e deja pe
  televizor, trebuie dezinstalat mai întâi**, iar după aceea te vei autentifica din nou. Contul și
  abonamentul Dinbox nu sunt afectate; se înlocuiește doar aplicația de pe televizor.
* Dacă ai deja o versiune *Dinbox Reborn* mai veche, cea nouă se instalează peste ea și rămâi
  autentificat.

**Linkul de descărcare** (îl vei tasta la Calea A sau B):

```
https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix11-beta/Dinbox-2.6.1-fix11-beta.apk
```

Un cod Downloader scurt pentru această versiune (un număr, mai ușor de tastat cu telecomanda) va fi
adăugat aici în curând. Codurile versiunilor mai vechi sunt în
[tabelul de descărcare](../README.md#descarcare).

---

<a name="calea-a"></a>
## Calea A: Fire TV, doar de pe televizor

### A1. Activează Developer Options (opțiunile pentru dezvoltatori)

Fire TV-urile mai noi ascund acest meniu.

1. Pe ecranul principal Fire TV, mergi la **Settings** (rotița din dreapta).
2. Deschide **My Fire TV**.
3. Dacă vezi **Developer Options**, treci la pasul A2.
4. Dacă nu, deschide **About**. Selectează primul rând, care e numele dispozitivului (de exemplu
   *Fire TV Stick 4K*). Apasă **butonul din mijloc (Select) de 7 ori**. Apare mesajul
   *"You are now a developer"*.
5. Apasă **Înapoi** (Back). **Developer Options** apare acum sub *My Fire TV*.

### A2. Instalează aplicația Downloader

1. Întoarce-te la ecranul principal și alege **Find** (lupa), apoi **Search**.
2. Tastează **Downloader**, alege aplicația portocalie **Downloader** (de la AFTVnews) și apasă
   **Get** sau **Download**. E gratuită.

### A3. Permite aplicației Downloader să instaleze aplicații

1. **Settings > My Fire TV > Developer Options**
2. Deschide **Install unknown apps**, găsește **Downloader** și pune-l pe **ON**.
   Pe Fire TV-urile mai vechi setarea se numește **Apps from Unknown Sources**. Pune-o pe **ON**.

### A4. Dezinstalează Dinbox oficial (doar dacă e instalat)

1. **Settings > Applications > Manage Installed Applications > Dinbox**
2. Alege **Uninstall** și confirmă.

Sari peste acest pas dacă ai deja Dinbox Reborn sau dacă nu ai deloc Dinbox.

### A5. Descarcă și instalează Dinbox Reborn

1. Deschide **Downloader**. Dacă cere permisiunea de a accesa fișierele, alege **Allow**.
2. În caseta de adresă tastează linkul de descărcare (din [Înainte de a începe](#inainte-de-a-incepe))
   exact, apoi apasă **Go**.
3. Așteaptă să se termine descărcarea (cam 81 MB). Apare un ecran de instalare. Alege **Install**.
4. Când apare *App installed*, alege **Done**. Downloader se poate oferi să șteargă (**Delete**)
   fișierul descărcat; alege **Delete** ca să eliberezi spațiu. Aplicația rămâne instalată.

### A6. Deschide Dinbox și autentifică-te

1. Găsește **Dinbox** la **Your Apps & Channels** sau ține apăsat butonul **Home** și alege **Apps**.
2. Autentifică-te ca de obicei.
3. Pornește un canal. **Gata.** Acum fă [setările pentru cea mai bună imagine și sunet](#setari).

**Curățenie opțională:** **Settings > My Fire TV > Developer Options > Install unknown apps >
Downloader > OFF**. O poți activa din nou când ai nevoie.

---

<a name="calea-b"></a>
## Calea B: Google TV / Android TV / Nvidia Shield, doar de pe televizor

Numele meniurilor de mai jos sunt cele de pe Google TV; alte televizoare Android folosesc nume
foarte asemănătoare. Dacă un nume e puțin diferit pe televizorul tău, caută varianta cea mai
apropiată.

### B1. Instalează aplicația Downloader

1. Pe ecranul principal, deschide **Apps** (sau **Google Play Store**).
2. Caută **Downloader**, alege aplicația portocalie **Downloader** de la AFTVnews și apasă
   **Install**. E gratuită.

### B2. Permite aplicației Downloader să instaleze aplicații

* **Google TV** (Chromecast cu Google TV, Google TV Streamer, Sony/TCL/Hisense mai noi):
  **Settings > Apps > Security & restrictions > Unknown sources > Downloader: ON**.
* **Nvidia Shield și televizoarele Android mai vechi:** **Settings > Device Preferences > Security &
  restrictions > Unknown sources > Downloader: ON**.
* Dacă televizorul întreabă prima dată când Downloader încearcă să instaleze ceva, alege
  **Settings** și activează **Allow from this source**.

### B3. Dezinstalează Dinbox oficial (doar dacă e instalat)

**Settings > Apps > Dinbox > Uninstall** (Shield / Android TV mai vechi: **Settings > Apps > See all
apps > Dinbox > Uninstall**).

### B4. Descarcă și instalează Dinbox Reborn

1. Deschide **Downloader**. Dacă cere permisiunea de a accesa fișierele, alege **Allow**.
2. Tastează linkul de descărcare (din [Înainte de a începe](#inainte-de-a-incepe)) exact, apoi
   apasă **Go**.
3. Când se termină descărcarea (cam 81 MB), alege **Install**, apoi **Done**. Lasă Downloader să
   șteargă fișierul descărcat, ca să eliberezi spațiu.

### B5. Deschide Dinbox și autentifică-te

1. Dinbox e la **Apps** (pe Google TV: **Apps > Your apps > See all**).
2. Autentifică-te ca de obicei.
3. Pornește un canal. **Gata.** Acum fă [setările pentru cea mai bună imagine și sunet](#setari).

---

<a name="calea-c"></a>
## Calea C: cu un PC cu Windows (Install-Dinbox.bat)

PC-ul comunică cu televizorul prin rețeaua de acasă și face instalarea pentru tine. Merge pentru
Fire TV și pentru Google TV / Android TV / Nvidia Shield. Mesajele programului de instalare sunt în
engleză; mai jos sunt explicate pe rând.

### C1. Descarcă fișierele pe PC

1. Deschide https://github.com/tassadaru/Dinbox-Reborn
2. Apasă butonul verde **Code**, apoi **Download ZIP**.
3. Deschide folderul **Descărcări** (Downloads), dă clic dreapta pe **Dinbox-Reborn-main.zip** și
   alege **Extragere totală...** (Extract All...), apoi **Extragere** (Extract).

   Acum ai un folder **Dinbox-Reborn-main** care conține `installer`, `releases` și altele.
   Aplicația propriu-zisă e în `releases`; programul de instalare o găsește singur.

### C2. adb: nu ai nimic de făcut, îl aduce programul de instalare

Programul de instalare are nevoie de un mic instrument gratuit de la Google, numit **adb**, ca să
comunice cu televizorul. Majoritatea PC-urilor nu îl au. **Prima dată când pornești programul de
instalare, te întreabă:**

```
adb (the tool that talks to the TV) is not on this PC yet.
Download it now? (Y/n)
```

(„adb nu e încă pe acest PC. Îl descarc acum?”) Apasă doar **Enter**. Descarcă *platform-tools*
oficial de la Google (cam 8 MB) în folderul `installer` și verifică dacă `adb.exe` e semnat cu
adevărat de Google. Data viitoare e deja acolo.

<details>
<summary>PC-ul nu are internet sau descărcarea eșuează? Fă-o de mână</summary>

1. Descarcă **SDK Platform-Tools for Windows** de la Google:
   https://dl.google.com/android/repository/platform-tools-latest-windows.zip
2. Dă clic dreapta pe ZIP și alege **Extragere totală...**. Obții un folder numit
   **platform-tools**.
3. Mută folderul `platform-tools` în folderul `installer`, ca să arate așa:

   ```
   Dinbox-Reborn-main\
     installer\
       Install-Dinbox.bat
       platform-tools\
         adb.exe        <- trebuie să fie aici
     releases\
       Dinbox-2.6.1-fix11-beta.apk
   ```
</details>

### C3. Activează depanarea (debugging) pe televizor

* **Fire TV:** **Settings > My Fire TV > Developer Options > ADB debugging: ON**. Dacă nu vezi
  *Developer Options*, fă întâi pasul **A1**.
* **Google TV / Android TV:** mai întâi fă să apară opțiunile pentru dezvoltatori: **Settings >
  System > About**, selectează **Android TV OS build** și apasă **butonul din mijloc de 7 ori**
  (*"You are now a developer"*). Apoi **Settings > System > Developer options > USB debugging: ON**.
* **Nvidia Shield:** **Settings > Device Preferences > About**, apasă de 7 ori pe **Build**. Apoi
  **Settings > Device Preferences > Developer options > Network debugging: ON**.

Dacă apare un avertisment, alege **OK** / **Turn On**.

### C4. Află adresa IP a televizorului

* **Fire TV:** **Settings > My Fire TV > About > Network**.
* **Google TV / Android TV / Shield:** **Settings > Network & Internet**, apoi selectează rețeaua
  Wi-Fi sau Ethernet.

Notează **adresa IP**. Arată ca `192.168.1.23`.

### C5. Pornește programul de instalare

1. În folderul `installer`, dă dublu clic pe **Install-Dinbox.bat**.
   * Dacă Windows afișează *„Windows a protejat PC-ul”* (*"Windows protected your PC"*), apasă
     **Mai multe informații** (More info), apoi **Executare oricum** (Run anyway). Se întâmplă
     pentru că fișierul a fost descărcat de pe internet.
2. Se deschide o fereastră albastră sau neagră. **Doar prima dată**, se oferă să descarce adb (vezi
   C2): apasă **Enter**. Apoi cere adresa IP a televizorului. Tastează IP-ul de la pasul C4 și apasă
   **Enter**.
3. **Uită-te la televizor.** Apare o casetă: *"Allow USB debugging?"* (sau *"Allow network
   debugging?"*). Bifează **Always allow from this computer** și alege **OK** / **Allow**. (Chiar
   dacă scrie USB, e vorba de conexiunea prin rețea.)
4. Fereastra arată modelul televizorului și versiunea Android, apoi începe instalarea. Durează
   **1–3 minute**.
5. **Dacă Dinbox oficial e instalat**, fereastra întreabă:
   `Uninstall the current Dinbox and install the fixed one? (y/N)`
   („Dezinstalez Dinbox actual și îl instalez pe cel reparat?”) Tastează **y** și apasă **Enter**.
   Orice altceva anulează și nu se schimbă nimic.
6. Când scrie **Installed**, Dinbox se deschide singur pe televizor. Autentifică-te și pornește un
   canal live.
7. Înapoi la PC, fereastra scrie
   `When a live channel is playing, press Enter to check the player` („Când rulează un canal live,
   apasă Enter ca să verific playerul”). Apasă **Enter**.
   * Mesajul verde **OK: Dinbox is not using the leaking native player** înseamnă că totul a mers.
8. Apasă încă o dată **Enter** ca să închizi fereastra.

Repetă C4 și C5 pentru fiecare televizor în plus; ai nevoie doar de adresa IP a noului televizor.

**Curățenie opțională:** pe televizor, pune **ADB debugging** / **USB debugging** / **Network
debugging** înapoi pe **OFF**.

---

<a name="actualizare"></a>
## Actualizarea la o versiune mai nouă

Ai deja Dinbox Reborn? O versiune mai nouă se instalează **peste** cea veche și **rămâi
autentificat**:

* **Automat (din fix11-beta):** Dinbox Reborn verifică singur pe GitHub, primul lucru la pornire. Când apare o
  versiune nouă, pe ecranul de start vezi o fereastră: alege **Actualizează / Update**, așteaptă
  descărcarea (procentul apare în mijlocul ecranului), apoi apasă **Install**. Prima dată, Fire TV
  poate cere să permiți instalarea pentru Dinbox: *Settings > My Fire TV > Developer Options >
  Install unknown apps > Dinbox*: **On** (fereastra are un buton care deschide setările). Fire TV
  închide Dinbox când activezi opțiunea: deschide Dinbox din nou și actualizarea continuă singură. **Mai târziu / Later** te întreabă la
  următoarea pornire; **Sari peste / Skip** nu mai întreabă pentru acea versiune.

* **Pe televizor:** deschide Downloader și tastează codul sau linkul versiunii noi ([pagina
  proiectului](https://github.com/tassadaru/Dinbox-Reborn/blob/main/README.md) arată mereu cea mai
  nouă versiune sus), apoi **Install**. Nu dezinstalezi nimic.
* **Cu PC-ul:** descarcă din nou ZIP-ul (C1) și pornește **Install-Dinbox.bat** (C5).

Revenirea la o versiune Dinbox Reborn **mai veche** e diferită: Android refuză să instaleze o
versiune mai mică peste una mai mare, așa că dezinstalează întâi Dinbox, instalează versiunea mai
veche și autentifică-te din nou. Toate versiunile mai vechi sunt în
[tabelul de descărcare](../README.md#descarcare). Versiunea de rezervă testată mult timp este
**fix2**: cod Downloader **4700553**, sau linkul
`https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix2/Dinbox-2.6.1-fix2.apk`

---

<a name="setari"></a>
## Setări pentru cea mai bună imagine și cel mai bun sunet

Fă asta o singură dată. Aplicația cere televizorului rata de reîmprospătare potrivită și cel mai
bun sunet, dar setările dispozitivului decid dacă are voie.

| | Fire TV | Google TV / Android TV / Nvidia Shield |
|---|---|---|
| **Rata de reîmprospătare urmează canalul** (mișcare fluidă, 50 Hz pentru canalele europene) | *Settings > Display & Sounds > Display > Match Original Frame Rate*: **On** | *Settings > Display & Sound > Advanced display settings > Match content frame rate*: **Seamless only** sau **Always** (Shield: *Match content frame rate*) |
| **Sunet surround / Dolby** către un soundbar sau receiver | *Settings > Display & Sounds > Audio > Surround Sound*: **Best Available** | *Settings > Display & Sound > Advanced sound settings > Surround sound*: **Auto** |

Ai doar difuzoarele televizorului sau căști? Lasă setarea de sunet cum e: aplicația redă atunci
stereo.

---

<a name="favorite"></a>
## Favorite

Favoritele sunt păstrate pe televizor. La prima pornire, cele pe care le ai deja la furnizor sunt
copiate o singură dată.

**Profiluri:** mai multe liste de favorite pe același televizor (de exemplu câte una pentru fiecare
persoană). Apasă **Meniu ☰ pe ecranul de start** (sau ține apăsat **OK** acolo, pe telecomenzile fără Meniu) ca să alegi, adaugi, redenumești sau ștergi un
profil; pentru nume apare tastatura Fire TV. Cu 2 sau mai multe profiluri, Dinbox întreabă **Cine se
uită? / Who's watching?** la fiecare pornire. Profilul principal (**Principal**) se sincronizează cu
contul tău de la furnizor: ce schimbi pe televizor ajunge imediat la furnizor, iar schimbările făcute
pe alt dispozitiv sau în aplicația oficială ajung aici la pornirea următoare. Celelalte profiluri rămân
pe acest televizor.

| Unde | Buton | Ce face |
|---|---|---|
| Orice listă de canale sau filme | **OK** | Redă (întotdeauna) |
| Orice listă de canale sau filme | **OK ținut apăsat** (cam o jumătate de secundă) | Un meniu: **Redă**, **Adaugă la favorite** sau **Elimină din favorite** (după caz) |
| Favorite (canale) | **OK ținut apăsat** | Un meniu: **Redă**, **Mută…** (Mai sus sau Mai jos, apoi continui cu săgețile, Primul, Ultimul, Mutare liberă cu săgețile și OK = gata, Ordine automată: listă / nume / dată / personalizată; merge și când Favorite e o listă, și când e o grilă de casete), **Elimină**. Merge cu orice telecomandă (Xiaomi Mi Box, Google TV Streamer, ...) |
| Favorite (canale) | **Meniu ☰** (telecomanda Fire TV) | Schimbă ordinea: *ca în lista canalelor*, *după nume*, *după data adăugării*, *personalizată* |
| Favorite (canale) | **⏪ / ⏩** (telecomanda Fire TV) | Mută canalul selectat în sus / în jos |
| Ecranul de start | **Meniu ☰**, sau **OK ținut apăsat** fără nimic selectat | Profiluri: alegi, adaugi, redenumești, ștergi (pe ecranul de start, meniul OK ținut apăsat are și linia Profiluri) |

Un favorit pe care furnizorul l-a scos rămâne 90 de zile la finalul listei, gri și marcat
*indisponibil*; dacă revine, redevine normal.

**Copie de siguranță (de pe un PC cu Windows, doar favoritele):** după pașii C1–C4 (ZIP extras,
debugging activat, adresa IP), dă dublu clic pe `Backup-Favourites.bat` din folderul `installer`
și scrie IP-ul televizorului. Favoritele sunt salvate în `installer\favourites-backup\<data-ora>`.
Pentru a le pune înapoi (de exemplu după o reinstalare), dă dublu clic pe `Restore-Favourites.bat`,
scrie IP-ul și răspunde **y**; apoi deschide Dinbox.

---

## A funcționat?

* Dinbox se deschide și redă canalele ca înainte.
* Verificarea versiunii: Fire TV **Settings > Applications > Manage Installed Applications >
  Dinbox**; Google TV / Android TV **Settings > Apps > Dinbox**. Arată versiunea **2.6.1-fix11-beta**. Versiunea apare și pe ecranul de start, sub ID-ul de utilizator.
* Nu mai apar încetiniri sau blocări după vizionări lungi.
* Dacă fluxul cade, imaginea revine singură în câteva secunde până la jumătate de minut, în loc să
  rămână neagră până schimbi canalul.
* Televizorul trece la rata de reîmprospătare a canalului (50 Hz pentru canalele europene) dacă
  setarea de rată de cadre e activată (vezi setările de mai sus). Unele televizoare arată asta scurt
  într-un colț.
* Sunet: la câteva secunde după ce pornește un canal, aplicația alege pista audio cu cele mai multe
  canale pe care difuzoarele tale le pot reda efectiv: 5.1 / Dolby cu un soundbar sau receiver
  surround, stereo cu difuzoarele televizorului. Nu schimbă niciodată limba. Dacă alegi singur o
  pistă în meniul audio din Dinbox, alegerea ta are prioritate.
* Un canal pe care playerul principal nu îl poate reda (de exemplu Eurosport 4K) trece singur pe al
  doilea player (VLC); poți vedea imaginea repornind o dată. Apoi are sunet ca de obicei.
* Canalele cu mai multe piste audio (de ex. română și engleză) le arată pe toate în meniul de
  sunet / audio din Dinbox, ca să poți schimba oricând.
* Imaginea își păstrează forma (**Fit**) implicit. Meniul de format al imaginii din Dinbox oferă
  Fit, Zoom, Fill (întindere), 16:9 și 4:3; alegerea ta rămâne pentru toate canalele și VOD-urile.
* Dinbox nu mai cere acces la fotografii și fișiere media; nu are nevoie de el.

---

## Ceva n-a mers?

| Ce vezi | Ce faci |
|---|---|
| **App not installed** (Downloader) sau **INSTALL_FAILED_UPDATE_INCOMPATIBLE** | Dinbox oficial e încă instalat. Dezinstalează-l (A4 / B3), apoi încearcă din nou. Programul de instalare de pe PC se oferă să facă asta pentru tine. |
| **App not installed** când revii la o versiune mai veche | Android nu instalează o versiune mai mică peste una mai mare. Dezinstalează întâi Dinbox, apoi instalează versiunea mai veche. |
| **There was a problem parsing the package** (Downloader) | Descărcarea a fost incompletă. Șterge-o și descarcă din nou; verifică dacă linkul e tastat exact. |
| Downloader spune că **nu poate instala aplicații** | Permite-i: A3 (Fire TV) sau B2 (Google TV / Android TV). |
| Downloader arată **404** sau o pagină web în loc să descarce | Linkul are o greșeală (literele mari contează: `Dinbox-Reborn`, `Dinbox-2.6.1-fix11-beta.apk`). |
| **Could not connect** (programul de pe PC) | Verifică dacă depanarea e pe **ON** (C3), dacă IP-ul e corect (C4) și dacă PC-ul și televizorul sunt în aceeași rețea. Pornește din nou programul și **uită-te la televizor** după caseta *Allow debugging*. Dacă ai ratat-o, programul așteaptă cam 30 de secunde și renunță; pornește-l din nou. |
| **Download failed** (adb) | PC-ul nu are internet sau un firewall ori antivirus a blocat `dl.google.com`. Fă pașii manuali de la C2 (*Fă-o de mână*). |
| **adb.exe is not validly signed by Google** | Descărcarea a fost deteriorată sau modificată, așa că programul a refuzat-o. Pornește din nou programul. Dacă se repetă, fă pașii manuali de la C2. |
| **Not found: ...Dinbox-2.6.1-fix11-beta.apk** | Păstrează folderele `installer` și `releases` împreună, cum au venit în ZIP. Sau pune `Dinbox-2.6.1-fix11-beta.apk` chiar lângă `Install-Dinbox.bat`. |
| Fereastra clipește și se închide imediat | Verifică dacă ai extras ZIP-ul (C1) și nu îl pornești din interiorul ZIP-ului. Dacă tot se închide, deschide folderul `installer`, dă clic în bara de adresă de sus, tastează `cmd` și apasă **Enter**, apoi tastează `Install-Dinbox.bat` și apasă **Enter**. Fereastra rămâne atunci deschisă și poți citi eroarea. |
| Mesaj roșu **WARNING: native MediaPlayer session(s)** | Închide complet Dinbox (Fire TV: **Settings > Applications > Manage Installed Applications > Dinbox > Force stop**; Google TV: **Settings > Apps > Dinbox > Force stop**), deschide-l din nou, pornește un canal și verifică din nou. |
| Imaginea se înnegrește câteva secunde, apoi revine | E normal. Se reînnoiește linkul fluxului sau reconectarea automată își face treaba. |
| Televizorul rămâne la 60 Hz | Activează setarea de rată de cadre (vezi [Setări](#setari)). |
| Soundbar-ul arată tot stereo / PCM | Activează surround în setările televizorului (vezi [Setări](#setari)). Multe canale emit doar stereo; atunci stereo e corect. |
| Sunetul nu e sincronizat cu imaginea sau nu există sunet pe un canal | Te rog semnalează (ce canal, ce dispozitiv). Între timp încearcă alt canal sau instalează versiunea de rezervă **fix2** (vezi [Actualizare](#actualizare)). |

Un jurnal al fiecărei rulări a programului de pe PC e salvat în `installer\logs\`. E util dacă ai
nevoie să ceri ajutorul cuiva.

---

## Revenirea la Dinbox oficial

* **Pe televizor:** dezinstalează Dinbox (A4 / B3). Apoi instalează Dinbox oficial cum l-ai
  instalat inițial și autentifică-te.
* **Cu PC-ul:** pune APK-ul oficial Dinbox 2.6.1 în folderul `installer`, cu numele
  **Dinbox-2.6.1-original.apk**. Apoi dă dublu clic pe **Restore-Original-Dinbox.bat**, tastează
  IP-ul și răspunde **y**. Acest depozit nu include APK-ul oficial.

Notă: versiunea oficială readuce problemele pe care le rezolvă această versiune (scurgerea de
memorie, ecranele negre).

---

## Întrebări

**Contul sau datele mele de autentificare sunt salvate în această aplicație?** Nu. Aplicația nu
conține date de cont. Te autentifici cu propriul cont, exact ca în aplicația oficială.

**Se actualizează singură?** Nu. Actualizările Dinbox oficial nu se instalează peste această
versiune. Dacă apare un *Dinbox Reborn* mai nou, instalează-l la fel: se pune peste cel vechi și
rămâi autentificat. Ce s-a schimbat în fiecare versiune găsești în
[istoricul versiunilor](../README.md#istoric).

**Pe ce dispozitive merge?** Pe orice Fire TV Stick, Fire TV Cube și televizor Fire TV de la Fire
OS 3 până la Fire OS 8, pe Google TV, Nvidia Shield și box-uri Android TV cu Android 4.2 sau mai nou.

**E sigură?** Modificările sunt publicate integral în acest depozit (vezi
[`../docs/TECHNICAL.md`](../docs/TECHNICAL.md), în engleză) și poți reconstrui singur aplicația cu
[`../scripts/build.sh`](../scripts/build.sh). Rămâne totuși o versiune neoficială, așa că o
folosești pe propriul risc.

---

<a name="dictionar"></a>
## Mic dicționar

* **APK:** un fișier de aplicație Android, ca un `.exe` pe Windows. *Dinbox-2.6.1-fix11-beta.apk* este
  aplicația.
* **Sideloading:** instalarea unei aplicații dintr-un fișier, nu din magazinul de aplicații. Asta
  face aici Downloader.
* **Downloader:** o aplicație gratuită care descarcă un fișier de la un link și îl instalează.
* **Cod Downloader:** un număr scurt (de exemplu **2480019**) care, tastat în Downloader, deschide
  un link lung. Codurile sunt făcute cu serviciul AFTVnews (aftv.news).
* **Unknown sources / Install unknown apps:** setarea televizorului care permite unei aplicații
  (Downloader) să instaleze alte aplicații.
* **Developer options:** un meniu de setări ascuns; apare după ce apeși de 7 ori pe numele
  dispozitivului sau pe numărul versiunii (build).
* **Adresă IP:** numărul televizorului în rețeaua de acasă, de exemplu `192.168.1.23`. Programul de
  instalare de pe PC are nevoie de ea ca să găsească televizorul.
* **adb / debugging (depanare):** modul prin care un PC poate instala aplicații pe televizor prin
  rețea. E necesar doar la Calea C; îl poți dezactiva după aceea.
* **Rată de cadre / rată de reîmprospătare:** câte imagini pe secundă. Televiziunea europeană e
  25/50, așa că televizorul ar trebui să ruleze la 50 Hz pentru mișcare fluidă.
* **Passthrough / Dolby / 5.1:** sunet surround trimis neatins către un soundbar sau receiver, care
  îl redă apoi pe toate difuzoarele.
