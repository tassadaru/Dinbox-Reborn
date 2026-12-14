**Română** · [English](README.en.md)

# Cum instalezi Dinbox Reborn: ghid pas cu pas pentru începători

Acest ghid instalează **Dinbox Reborn** (Dinbox 2.6.1-fix12, cea mai nouă versiune) pe:

* un **Fire TV Stick**, **Fire TV Cube** sau un **televizor Fire TV** de la Amazon (Toshiba,
  Insignia, Omni, ...), sau
* un dispozitiv **Google TV / Android TV**: Chromecast cu Google TV, Google TV Streamer, **Nvidia
  Shield**, Xiaomi Mi Box, televizoare Android Sony / Philips / TCL / Hisense și alte boxe.

Nu ai nevoie de cunoștințe tehnice: fă pașii în ordine, unul câte unul. Cuvintele pe care poate nu
le cunoști sunt explicate în [micul dicționar](#dictionar) de la final.

**Despre numele meniurilor:** sunt scrise în engleză, exact cum apar pe Fire TV (Fire TV nu are
meniuri în română). Pe un televizor Google TV / Android TV setat în română, caută echivalentul, de
exemplu *Settings* = *Setări*, *Apps* = *Aplicații*. Aplicația Downloader și programul de pe PC
au și ele butoane și mesaje în engleză; le explicăm pe rând.

## Ce cale aleg?

| Ai... | Folosește |
|---|---|
| Un Fire TV (stick, cube sau televizor) și doar telecomanda | **[Calea A](#calea-a)**, cam 10 minute |
| Un Google TV / Android TV / Nvidia Shield și doar telecomanda | **[Calea B](#calea-b)**, cam 10 minute |
| Un PC cu Windows în aceeași rețea, sau mai multe televizoare de făcut | **[Calea C](#calea-c)**, cam 15 minute (merge pentru ambele tipuri de televizor) |
| Deja Dinbox Reborn și vrei versiunea nouă | **[Actualizare](#actualizare)**, de obicei se face singură |

---

<a name="inainte-de-a-incepe"></a>
## Înainte de a începe: citește asta

**Pregătește datele de autentificare Dinbox** (utilizatorul și parola, sau ce folosești de obicei
ca să intri în Dinbox).

* Dinbox Reborn e semnat altfel decât Dinbox oficial. Așa că **dacă Dinbox oficial e pe televizor,
  trebuie dezinstalat întâi**, iar apoi te autentifici din nou. Contul și abonamentul nu se schimbă;
  se înlocuiește doar aplicația de pe televizor.
* Ai deja o versiune *Dinbox Reborn* mai veche? Cea nouă se pune peste ea și rămâi autentificat.

**Codul Downloader** (îl tastezi la Calea A sau B): **4686929**
E un număr, ușor de tastat cu telecomanda (sau îl poți spune cu telecomanda vocală). În Downloader,
codul deschide acest link de descărcare. Dacă un cod nu merge, tastează linkul întreg:

```
https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix12/Dinbox-2.6.1-fix12.apk
```

Codurile versiunilor mai vechi sunt în [tabelul de descărcare](../README.md#descarcare).

---

<a name="calea-a"></a>
## Calea A: Fire TV, doar de pe televizor

### A1. Activează Developer Options (opțiunile pentru dezvoltatori)

Fire TV-urile mai noi ascund acest meniu. Îl faci să apară așa:

1. Pe ecranul principal, mergi la **Settings** (rotița din dreapta).
2. Deschide **My Fire TV**.
3. Vezi **Developer Options** în listă? Treci la pasul A2.
4. Nu îl vezi? Deschide **About**, stai pe primul rând (numele dispozitivului, de exemplu *Fire TV
   Stick 4K*) și apasă **butonul din mijloc de 7 ori**. Apare *"You are now a developer"*.
5. Apasă **Înapoi** (Back). **Developer Options** e acum sub *My Fire TV*.

### A2. Instalează aplicația Downloader

1. Întoarce-te pe ecranul principal și alege **Find** (lupa), apoi **Search**.
2. Tastează **Downloader**, alege aplicația portocalie **Downloader** (de la AFTVnews) și apasă
   **Get** sau **Download**. E gratuită.

### A3. Permite aplicației Downloader să instaleze aplicații

1. Mergi la **Settings > My Fire TV > Developer Options**.
2. Deschide **Install unknown apps**, găsește **Downloader** și pune-l pe **ON**.
   Pe Fire TV-urile mai vechi setarea se numește **Apps from Unknown Sources**; pune-o pe **ON**.

### A4. Dezinstalează Dinbox oficial (doar dacă e instalat)

1. Mergi la **Settings > Applications > Manage Installed Applications > Dinbox**.
2. Alege **Uninstall** și confirmă.

Ai deja Dinbox Reborn sau n-ai deloc Dinbox? Sari peste acest pas.

### A5. Descarcă și instalează Dinbox Reborn

1. Deschide **Downloader**. Dacă cere voie să acceseze fișierele, alege **Allow**.
2. În caseta de adresă tastează codul **4686929** (din [Înainte de a începe](#inainte-de-a-incepe)),
   apoi apasă **Go**. (Sau tastează linkul întreg.)
3. Așteaptă descărcarea (cam 53 MB). Apare ecranul de instalare: alege **Install**.
4. La *App installed* alege **Done**. Downloader se oferă să șteargă fișierul descărcat: alege
   **Delete**, ca să eliberezi spațiu. Aplicația rămâne instalată.

### A6. Deschide Dinbox și autentifică-te

1. Găsește **Dinbox** la **Your Apps & Channels**, sau ține apăsat butonul **Home** și alege
   **Apps**.
2. Autentifică-te ca de obicei.
3. Pornește un canal. **Gata.** Mai fă o singură dată [setarea pentru sunet](#setari).

**Curățenie (opțional):** **Settings > My Fire TV > Developer Options > Install unknown apps >
Downloader > OFF**. O poți porni din nou oricând ai nevoie.

---

<a name="calea-b"></a>
## Calea B: Google TV / Android TV / Nvidia Shield, doar de pe televizor

Meniurile de mai jos sunt cele de pe Google TV; alte televizoare Android au nume foarte
asemănătoare. Dacă un nume e puțin diferit la tine, alege varianta cea mai apropiată.

### B1. Instalează aplicația Downloader

1. Pe ecranul principal, deschide **Apps** (sau **Google Play Store**).
2. Caută **Downloader**, alege aplicația portocalie **Downloader** de la AFTVnews și apasă
   **Install**. E gratuită.

### B2. Permite aplicației Downloader să instaleze aplicații

* **Google TV** (Chromecast cu Google TV, Google TV Streamer, Sony / TCL / Hisense mai noi):
  **Settings > Apps > Security & restrictions > Unknown sources > Downloader: ON**.
* **Nvidia Shield și televizoarele Android mai vechi:** **Settings > Device Preferences > Security &
  restrictions > Unknown sources > Downloader: ON**.
* Dacă televizorul te întreabă abia când Downloader încearcă să instaleze ceva, alege **Settings**
  și pornește **Allow from this source**.

### B3. Dezinstalează Dinbox oficial (doar dacă e instalat)

**Settings > Apps > Dinbox > Uninstall** (Shield și Android TV mai vechi: **Settings > Apps > See
all apps > Dinbox > Uninstall**).

### B4. Descarcă și instalează Dinbox Reborn

1. Deschide **Downloader**. Dacă cere voie să acceseze fișierele, alege **Allow**.
2. Tastează codul **4686929** (din [Înainte de a începe](#inainte-de-a-incepe)), apoi apasă
   **Go**. (Sau tastează linkul întreg.)
3. După descărcare (cam 53 MB), alege **Install**, apoi **Done**. Lasă Downloader să șteargă
   fișierul descărcat, ca să eliberezi spațiu.

### B5. Deschide Dinbox și autentifică-te

1. Dinbox e la **Apps** (pe Google TV: **Apps > Your apps > See all**).
2. Autentifică-te ca de obicei.
3. Pornește un canal. **Gata.** Mai fă o singură dată [setarea pentru sunet](#setari).

---

<a name="calea-c"></a>
## Calea C: cu un PC cu Windows (Install-Dinbox.bat)

PC-ul vorbește cu televizorul prin rețeaua de acasă și face instalarea în locul tău. Merge pentru
Fire TV și pentru Google TV / Android TV / Nvidia Shield. Programul are mesaje în engleză; mai jos
îți spunem ce înseamnă fiecare.

### C1. Descarcă fișierele pe PC

1. Deschide https://github.com/tassadaru/Dinbox-Reborn
2. Apasă butonul verde **Code**, apoi **Download ZIP**.
3. Deschide folderul **Descărcări** (Downloads), dă clic dreapta pe **Dinbox-Reborn-main.zip** și
   alege **Extragere totală...** (Extract All...), apoi **Extragere** (Extract).

   Acum ai un folder **Dinbox-Reborn-main**, cu folderele `installer`, `releases` și altele.
   Aplicația e în `releases`; programul o găsește singur.

### C2. adb: nu ai nimic de făcut, îl aduce programul

Programul are nevoie de un mic instrument gratuit de la Google, **adb**, ca să vorbească cu
televizorul. Majoritatea PC-urilor nu îl au, așa că **prima dată programul te întreabă:**

```
adb (the tool that talks to the TV) is not on this PC yet.
Download it now? (Y/n)
```

(„adb nu e încă pe acest PC. Îl descarc acum?”) Apasă doar **Enter**. Programul descarcă de la Google
pachetul oficial *platform-tools* (cam 8 MB) și verifică dacă `adb.exe` e semnat cu adevărat de
Google. Data viitoare e deja acolo.

<details>
<summary>PC-ul nu are internet sau descărcarea nu merge? Fă-o de mână</summary>

1. Descarcă **SDK Platform-Tools for Windows** de la Google:
   https://dl.google.com/android/repository/platform-tools-latest-windows.zip
2. Dă clic dreapta pe ZIP și alege **Extragere totală...**. Obții un folder **platform-tools**.
3. Mută folderul `platform-tools` în folderul `installer`, ca să arate așa:

   ```
   Dinbox-Reborn-main\
     installer\
       Install-Dinbox.bat
       platform-tools\
         adb.exe        <- trebuie să fie aici
     releases\
       Dinbox-2.6.1-fix12.apk
   ```
</details>

### C3. Pornește depanarea (debugging) pe televizor

* **Fire TV:** **Settings > My Fire TV > Developer Options > ADB debugging: ON**. Nu vezi *Developer
  Options*? Fă întâi pasul **A1**.
* **Google TV / Android TV:** întâi fă să apară opțiunile pentru dezvoltatori: **Settings > System >
  About**, stai pe **Android TV OS build** și apasă **butonul din mijloc de 7 ori** (*"You are now a
  developer"*). Apoi **Settings > System > Developer options > USB debugging: ON**.
* **Nvidia Shield:** **Settings > Device Preferences > About**, apasă de 7 ori pe **Build**. Apoi
  **Settings > Device Preferences > Developer options > Network debugging: ON**.

Dacă apare un avertisment, alege **OK** sau **Turn On**.

### C4. Află adresa IP a televizorului

* **Fire TV:** **Settings > My Fire TV > About > Network**.
* **Google TV / Android TV / Shield:** **Settings > Network & Internet**, apoi alege rețeaua Wi-Fi
  sau Ethernet.

Notează **adresa IP**. Arată așa: `192.168.1.23`.

### C5. Pornește programul

1. În folderul `installer`, dă dublu clic pe **Install-Dinbox.bat**.
   * Dacă Windows spune *„Windows a protejat PC-ul”* (*"Windows protected your PC"*), apasă **Mai
     multe informații** (More info), apoi **Executare oricum** (Run anyway). Apare pentru că fișierul
     vine de pe internet.
2. Se deschide o fereastră. **Doar prima dată** te întreabă de adb (vezi C2): apasă **Enter**. Apoi
   cere adresa IP a televizorului: tastează IP-ul de la C4 și apasă **Enter**.
3. **Uită-te la televizor.** Apare întrebarea *"Allow USB debugging?"* (sau *"Allow network
   debugging?"*). Bifează **Always allow from this computer** și alege **OK** / **Allow**. (Chiar
   dacă scrie USB, conexiunea e prin rețea.)
4. Fereastra arată modelul televizorului și versiunea Android, apoi instalează. Durează **1–3
   minute**.
5. **Dacă Dinbox oficial e instalat**, fereastra întreabă:
   `Uninstall the current Dinbox and install the fixed one? (y/N)`
   („Dezinstalez Dinbox actual și îl instalez pe cel reparat?”) Tastează **y** și apasă **Enter**.
   Orice alt răspuns anulează și nu schimbă nimic.
6. La **Installed**, Dinbox se deschide singur pe televizor. Autentifică-te și pornește un canal.
7. Pe PC, fereastra spune
   `When a live channel is playing, press Enter to check the player` („Când rulează un canal,
   apasă Enter ca să verific playerul”). Apasă **Enter**.
   * Mesajul verde **OK: Dinbox is not using the leaking native player** înseamnă că totul e bine.
8. Apasă încă o dată **Enter** ca să închizi fereastra.

Mai ai un televizor? Repetă C4 și C5; îți trebuie doar adresa lui IP.

**Curățenie (opțional):** pe televizor, pune **ADB debugging** / **USB debugging** / **Network
debugging** înapoi pe **OFF**.

---

<a name="actualizare"></a>
## Actualizarea la o versiune mai nouă

O versiune mai nouă se pune **peste** cea veche și **rămâi autentificat**, cu tot cu setări și
favorite.

* **Automat (de obicei nu trebuie să faci nimic):** la pornire, Dinbox Reborn verifică singur dacă
  a apărut o versiune nouă. Dacă da, apare o fereastră: alege **Actualizează / Update**, așteaptă
  descărcarea (procentul apare pe ecran), apoi apasă **Install**.
  * **Doar prima dată**, Fire TV îți cere să permiți ca Dinbox să instaleze aplicații: *Settings >
    My Fire TV > Developer Options > Install unknown apps > Dinbox*: **On**. Fereastra are un buton
    care te duce direct acolo. Fire TV închide Dinbox când pornești setarea: deschide Dinbox din nou
    și actualizarea continuă singură.
  * **Mai târziu / Later** te întreabă din nou la următoarea pornire; **Sari peste / Skip** nu mai
    întreabă pentru acea versiune.
* **De mână, pe televizor:** deschide Downloader, tastează codul sau linkul versiunii noi
  ([pagina proiectului](https://github.com/tassadaru/Dinbox-Reborn/blob/main/README.md) arată mereu
  cea mai nouă versiune sus) și alege **Install**. Nu dezinstalezi nimic.
* **Cu PC-ul:** descarcă din nou ZIP-ul (C1) și pornește **Install-Dinbox.bat** (C5).

Vrei să revii la o versiune **mai veche**? Android nu instalează o versiune mai mică peste una mai
mare, așa că: dezinstalează Dinbox, instalează versiunea mai veche și autentifică-te din nou. Toate
versiunile sunt în [tabelul de descărcare](../README.md#descarcare). Versiunea anterioară e **fix11**
(cod **9482754**); rezerva testată cel mai mult timp e **fix2** (cod **4700553**, sau linkul
`https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix2/Dinbox-2.6.1-fix2.apk`).

---

<a name="setari"></a>
## Setări pentru cea mai bună imagine și cel mai bun sunet

**Imaginea:** nu trebuie să setezi nimic. Dinbox trece singur televizorul pe rata potrivită fiecărui
canal (de exemplu 50 Hz pentru canalele europene), ca mișcarea să fie fluidă. Pe Nvidia Shield,
Xiaomi Mi Box, Google TV Streamer și alte boxe Android TV face la fel și pentru filme.

**Sunetul surround** (5.1, Dolby) către un soundbar sau receiver depinde de o setare a dispozitivului.
Fă-o o singură dată:

| | Fire TV | Google TV / Android TV / Nvidia Shield |
|---|---|---|
| **Sunet surround / Dolby** | *Settings > Display & Sounds > Audio > Surround Sound*: **Best Available** | *Settings > Display & Sound > Advanced sound settings > Surround sound*: **Auto** |
| *Opțional, doar filme pe Fire TV:* 23,976 / 24 Hz | *Settings > Display & Sounds > Display > Match Original Frame Rate*: **On** (și *Video Resolution*: **Auto**) | nu e nevoie |

Rândul opțional: pe Fire TV, sistemul lasă aplicațiile să treacă televizorul pe ratele de film
(23,976 sau 24 Hz) doar cu *Match Original Frame Rate* pornit. Fără el, canalele TV merg la fel de
bine (Dinbox comută singur la 50 Hz), iar filmele rulează la 59,94 Hz.

Ai doar difuzoarele televizorului sau căști? Lasă setarea de sunet cum e: Dinbox redă atunci stereo.

---

<a name="favorite"></a>
## Favorite

Favoritele stau pe televizor. La prima pornire, cele pe care le ai deja la furnizor sunt copiate o
singură dată.

**Televizorul decide:** ce adaugi sau elimini e trimis imediat și în contul tău de la furnizor, iar
dacă lista de acolo diferă (alt dispozitiv, aplicația oficială), e rescrisă de pe televizor la
pornirea următoare. Furnizorul nu schimbă niciodată favoritele de pe televizor.

| Unde | Buton | Ce face |
|---|---|---|
| Orice listă de canale sau filme | **OK** | Redă (întotdeauna) |
| Orice listă de canale sau filme | **OK ținut apăsat** (o jumătate de secundă) | Un meniu: **Redă**, **Adaugă la favorite** sau **Elimină din favorite** |
| Favorite (canale) | **OK ținut apăsat** | Un meniu: **Redă**, **Mută…**, **Elimină**. *Mută…* oferă: mai sus sau mai jos (apoi continui cu săgețile), primul, ultimul, mutare liberă (săgeți, apoi OK), ordine automată. Merge cu orice telecomandă |
| Favorite (canale) | **Meniu ☰** (telecomanda Fire TV) | Schimbă ordinea: *ca în lista canalelor*, *după nume*, *după data adăugării*, *personalizată* |
| Favorite (canale) | **⏪ / ⏩** (telecomanda Fire TV) | Mută canalul selectat în sus sau în jos |

Un favorit pe care furnizorul l-a scos rămâne 90 de zile la finalul listei, gri și marcat
*indisponibil*; dacă revine, redevine normal.

**Copie de siguranță (de pe un PC cu Windows, doar favoritele):** după pașii C1–C4 (ZIP extras,
debugging pornit, adresa IP), dă dublu clic pe `Backup-Favourites.bat` din folderul `installer` și
scrie IP-ul televizorului. Favoritele se salvează în `installer\favourites-backup\<data-ora>`. Ca
să le pui înapoi (de exemplu după o reinstalare), dă dublu clic pe `Restore-Favourites.bat`, scrie
IP-ul și răspunde **y**; apoi deschide Dinbox.

---

## A funcționat?

* Dinbox se deschide și redă canalele și filmele.
* **Versiunea:** apare pe ecranul de start, sub ID-ul de utilizator: **Dinbox Reborn 2.6.1-fix12
  (2060125)**. O vezi și în Fire TV **Settings > Applications > Manage Installed Applications >
  Dinbox** sau în Google TV / Android TV **Settings > Apps > Dinbox**.
* Nu mai apar încetiniri sau blocări după vizionări lungi.
* **Mișcarea e fluidă:** când pornește un canal, televizorul trece singur pe rata potrivită (de
  exemplu 50 Hz). Ecranul se poate înnegri o clipă atunci; unele televizoare arată rata scurt într-un
  colț.
* **Dacă transmisia se oprește**, imaginea rămâne pe ecran cu un mesaj și revine singură de obicei în
  câteva secunde.
* **Sunetul:** Dinbox alege pista audio cu cele mai multe canale pe care difuzoarele tale le pot
  reda (5.1 / Dolby cu un soundbar sau receiver, stereo cu difuzoarele televizorului). Nu schimbă
  niciodată limba. Pista pe care o alegi tu în meniul audio are întotdeauna prioritate.
* Canalele cu mai multe limbi (de exemplu română și engleză) le arată pe toate în meniul audio.
* Un canal pe care playerul principal nu-l poate reda trece singur pe VLC; imaginea poate reporni o
  dată.
* Imaginea își păstrează forma (**Fit**). Din meniul de format poți alege Fit, Zoom, Fill, 16:9 sau
  4:3; alegerea rămâne pentru toate canalele și filmele.
* Dinbox nu cere acces la fotografii și fișiere media; nu are nevoie.

---

## Ceva n-a mers?

| Ce vezi | Ce faci |
|---|---|
| **App not installed** (Downloader) sau **INSTALL_FAILED_UPDATE_INCOMPATIBLE** | Dinbox oficial e încă instalat. Dezinstalează-l (A4 / B3) și încearcă din nou. Programul de pe PC se oferă să facă asta pentru tine. |
| **App not installed** când revii la o versiune mai veche | Android nu instalează o versiune mai mică peste una mai mare. Dezinstalează întâi Dinbox, apoi instalează versiunea mai veche. |
| **There was a problem parsing the package** (Downloader) | Descărcarea a fost incompletă. Șterge fișierul și descarcă din nou. |
| Downloader spune că **nu poate instala aplicații** | Permite-i: A3 (Fire TV) sau B2 (Google TV / Android TV). |
| Downloader arată **404** sau o pagină web în loc să descarce | Linkul are o greșeală (literele mari contează: `Dinbox-Reborn`, `Dinbox-2.6.1-fix12.apk`). Sau folosește codul **4686929**. |
| Imaginea se oprește și apare *Imaginea s-a oprit… Reconectez…* | Furnizorul a întrerupt transmisia sau legătura a căzut. Nu trebuie să faci nimic: Dinbox cere singur un link nou și reîncearcă la fiecare 3 secunde, timp de un minut. Dacă tot nu merge, alege alt canal sau revino mai târziu. |
| Un canal arată o numărătoare și apoi *nu e disponibil acum* | Furnizorul trimite un flux gol pe acel canal. Încearcă mai târziu sau alt canal. |
| **Could not connect** (programul de pe PC) | Verifică dacă depanarea e pornită (C3), dacă IP-ul e corect (C4) și dacă PC-ul și televizorul sunt în aceeași rețea. Pornește din nou programul și **uită-te la televizor** după întrebarea *Allow debugging*; dacă o ratezi, programul renunță după cam 30 de secunde. |
| **Download failed** (adb) | PC-ul nu are internet sau un firewall ori antivirus a blocat `dl.google.com`. Fă pașii de mână de la C2. |
| **adb.exe is not validly signed by Google** | Descărcarea a fost deteriorată sau modificată, așa că programul a refuzat-o. Pornește din nou programul; dacă se repetă, fă pașii de mână de la C2. |
| **Not found: ...Dinbox-2.6.1-fix12.apk** | Păstrează folderele `installer` și `releases` împreună, cum au venit în ZIP. Sau pune `Dinbox-2.6.1-fix12.apk` lângă `Install-Dinbox.bat`. |
| Fereastra clipește și se închide imediat | Verifică dacă ai extras ZIP-ul (C1) și nu pornești programul din interiorul ZIP-ului. Dacă tot se închide: deschide folderul `installer`, dă clic în bara de adresă de sus, tastează `cmd`, apasă **Enter**, apoi tastează `Install-Dinbox.bat` și apasă **Enter**. Așa fereastra rămâne deschisă și poți citi eroarea. |
| Mesaj roșu **WARNING: native MediaPlayer session(s)** | Închide complet Dinbox (Fire TV: **Settings > Applications > Manage Installed Applications > Dinbox > Force stop**; Google TV: **Settings > Apps > Dinbox > Force stop**), deschide-l din nou, pornește un canal și verifică din nou. |
| Mișcarea nu e fluidă pe un canal TV | Te rog semnalează (ce canal, ce dispozitiv). Dinbox ar trebui să treacă televizorul singur pe rata canalului. |
| Filmele pe Fire TV rulează la 59,94 Hz | E normal fără setarea opțională *Match Original Frame Rate* (vezi [Setări](#setari)). |
| Soundbar-ul arată tot stereo / PCM | Pornește sunetul surround în setările dispozitivului (vezi [Setări](#setari)). Multe canale emit doar stereo; atunci stereo e corect. |
| Sunetul nu e sincronizat cu imaginea sau un canal n-are sunet | Te rog semnalează (ce canal, ce dispozitiv). Între timp încearcă alt canal sau versiunea anterioară **fix11** (vezi [Actualizare](#actualizare)). |

Programul de pe PC salvează un jurnal al fiecărei rulări în `installer\logs\`. E util dacă ceri
ajutorul cuiva.

---

## Revenirea la Dinbox oficial

* **Pe televizor:** dezinstalează Dinbox (A4 / B3). Apoi instalează Dinbox oficial cum l-ai
  instalat prima dată și autentifică-te.
* **Cu PC-ul:** pune APK-ul oficial Dinbox 2.6.1 în folderul `installer`, cu numele
  **Dinbox-2.6.1-original.apk**. Dă dublu clic pe **Restore-Original-Dinbox.bat**, tastează IP-ul și
  răspunde **y**. Acest depozit nu conține APK-ul oficial.

Atenție: versiunea oficială aduce înapoi problemele pe care le rezolvă Dinbox Reborn (scurgerea de
memorie, ecranele negre, sacadările).

---

## Întrebări

**Contul sau parola mea sunt în această aplicație?** Nu. Aplicația nu conține date de cont. Te
autentifici cu contul tău, exact ca în aplicația oficială.

**Se actualizează singură?** Da. La pornire verifică pe GitHub dacă a apărut o versiune Dinbox
Reborn nouă și ți-o propune; tu alegi dacă o instalezi. Actualizările Dinbox oficial nu se
instalează peste ea. Ce aduce fiecare versiune găsești în
[istoricul versiunilor](../README.md#istoric).

**Pe ce dispozitive merge?** Pe orice Fire TV Stick, Fire TV Cube și televizor Fire TV cu Fire OS 3
până la 8, pe Google TV, Nvidia Shield, Xiaomi Mi Box și alte boxe Android TV cu Android 4.2 sau mai
nou.

**E sigură?** Toate modificările sunt publice în acest depozit (vezi
[`../docs/TECHNICAL.md`](../docs/TECHNICAL.md), în engleză) și oricine poate reconstrui aplicația cu
[`../scripts/build.sh`](../scripts/build.sh). Rămâne totuși o versiune neoficială, pe care o
folosești pe propriul risc.

---

<a name="dictionar"></a>
## Mic dicționar

* **APK:** un fișier de aplicație Android, ca un `.exe` pe Windows. *Dinbox-2.6.1-fix12.apk* este
  aplicația.
* **Downloader:** o aplicație gratuită care descarcă un fișier de la un link și îl instalează.
* **Cod Downloader:** un număr scurt (de exemplu **4686929**) care, tastat în Downloader, deschide un
  link lung. Codurile sunt făcute cu serviciul AFTVnews (aftv.news).
* **Sideloading:** instalarea unei aplicații dintr-un fișier, nu din magazinul de aplicații. Asta
  face Downloader aici.
* **Unknown sources / Install unknown apps:** setarea care permite unei aplicații (Downloader sau
  Dinbox) să instaleze alte aplicații.
* **Developer options:** un meniu de setări ascuns; apare după ce apeși de 7 ori pe numele
  dispozitivului sau pe numărul versiunii.
* **Adresă IP:** numărul televizorului în rețeaua de acasă, de exemplu `192.168.1.23`. Programul de
  pe PC are nevoie de el ca să găsească televizorul.
* **adb / debugging (depanare):** felul în care un PC poate instala aplicații pe televizor prin
  rețea. E nevoie de el doar la Calea C; după aceea îl poți opri.
* **Rată de cadre / rată de reîmprospătare:** câte imagini pe secundă are canalul și câte afișează
  televizorul. Televiziunea europeană are 25 sau 50, așa că televizorul ar trebui să meargă la 50 Hz;
  filmele au 23,976 sau 24. Dinbox le potrivește singur.
* **ExoPlayer / VLC:** cele două playere din Dinbox. ExoPlayer redă aproape tot; VLC preia singur
  canalele pe care ExoPlayer nu le poate reda.
* **Passthrough / Dolby / 5.1:** sunet surround trimis neatins către un soundbar sau receiver, care
  îl redă pe toate difuzoarele.
