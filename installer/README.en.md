[Română](README.md) · **English**

# How to install Dinbox Reborn: a step-by-step guide for beginners

This guide installs **Dinbox Reborn** (Dinbox 2.6.1-fix13, the latest version) on:

* an Amazon **Fire TV Stick**, **Fire TV Cube** or **Fire TV television** (Toshiba, Insignia, Omni,
  ...), or
* a **Google TV / Android TV** device: Chromecast with Google TV, Google TV Streamer, **Nvidia
  Shield**, Xiaomi Mi Box, Sony / Philips / TCL / Hisense Android TVs and other boxes.

You don't need any technical knowledge: do the steps in order, one at a time. Words you may not know
are explained in the [little dictionary](#little-dictionary) at the end.

## Which way should I use?

| You have... | Use |
|---|---|
| A Fire TV (stick, cube or television) and just the remote | **[Way A](#way-a-fire-tv-on-the-tv-only)**, about 10 minutes |
| A Google TV / Android TV / Nvidia Shield and just the remote | **[Way B](#way-b-google-tv--android-tv--nvidia-shield-on-the-tv-only)**, about 10 minutes |
| A Windows PC on the same network, or several TVs to do | **[Way C](#way-c-with-a-windows-pc-install-dinboxbat)**, about 15 minutes (works for both kinds of TV) |
| Dinbox Reborn already, and you want the new version | **[Update](#updating-to-a-newer-version)**, usually happens by itself |

---

## Before you start: read this

**Have your Dinbox login ready** (your username and password, or whatever you normally use to get
into Dinbox).

* Dinbox Reborn is signed differently from the official Dinbox. So **if the official Dinbox is on
  the TV, it has to be uninstalled first**, and then you log in again. Your account and subscription
  don't change; only the app on the TV is replaced.
* Already have an older *Dinbox Reborn*? The new one goes on top of it and you stay logged in.

**The Downloader code** (you'll type it in Way A or B): **4476252**
It's a number, easy to type with the remote (or say it with the voice remote). In Downloader, the
code opens this download link. If a code doesn't work, type the whole link:

```
https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix13/Dinbox-2.6.1-fix13.apk
```

Codes for older versions are in the [download table](../README.en.md#download).

---

## Way A: Fire TV, on the TV only

### A1. Turn on Developer Options

Newer Fire TVs hide this menu. Here's how to make it appear:

1. On the home screen, go to **Settings** (the gear on the right).
2. Open **My Fire TV**.
3. See **Developer Options** in the list? Go to step A2.
4. Don't see it? Open **About**, stay on the first line (the device name, e.g. *Fire TV Stick 4K*)
   and press the **middle button 7 times**. *"You are now a developer"* appears.
5. Press **Back**. **Developer Options** is now under *My Fire TV*.

### A2. Install the Downloader app

1. Go back to the home screen and choose **Find** (the magnifying glass), then **Search**.
2. Type **Downloader**, choose the orange **Downloader** app (by AFTVnews) and press **Get** or
   **Download**. It's free.

### A3. Allow Downloader to install apps

1. Go to **Settings > My Fire TV > Developer Options**.
2. Open **Install unknown apps**, find **Downloader** and set it to **ON**.
   On older Fire TVs the setting is called **Apps from Unknown Sources**; set it to **ON**.

### A4. Remove the official Dinbox (only if it's installed)

1. Go to **Settings > Applications > Manage Installed Applications > Dinbox**.
2. Choose **Uninstall** and confirm.

Already have Dinbox Reborn, or no Dinbox at all? Skip this step.

### A5. Download and install Dinbox Reborn

1. Open **Downloader**. If it asks for permission to access files, choose **Allow**.
2. In the address box, type the code **4476252** (from [Before you start](#before-you-start-read-this)),
   then press **Go**. (Or type the whole link.)
3. Wait for the download (about 53 MB). The install screen appears: choose **Install**.
4. At *App installed*, choose **Done**. Downloader offers to delete the downloaded file: choose
   **Delete** to free up space. The app stays installed.

### A6. Open Dinbox and log in

1. Find **Dinbox** under **Your Apps & Channels**, or hold the **Home** button and choose **Apps**.
2. Log in as usual.
3. Start a channel. **Done.** Do the [sound setting](#settings-for-the-best-picture-and-sound) once.

**Tidy-up (optional):** **Settings > My Fire TV > Developer Options > Install unknown apps >
Downloader > OFF**. You can turn it back on whenever you need it.

---

## Way B: Google TV / Android TV / Nvidia Shield, on the TV only

The menus below are Google TV's; other Android TVs use very similar names. If a name is slightly
different on yours, choose the closest one.

### B1. Install the Downloader app

1. On the home screen, open **Apps** (or the **Google Play Store**).
2. Search for **Downloader**, choose the orange **Downloader** app by AFTVnews and press
   **Install**. It's free.

### B2. Allow Downloader to install apps

* **Google TV** (Chromecast with Google TV, Google TV Streamer, newer Sony / TCL / Hisense):
  **Settings > Apps > Security & restrictions > Unknown sources > Downloader: ON**.
* **Nvidia Shield and older Android TVs:** **Settings > Device Preferences > Security & restrictions
  > Unknown sources > Downloader: ON**.
* If the TV only asks when Downloader tries to install something, choose **Settings** and turn on
  **Allow from this source**.

### B3. Remove the official Dinbox (only if it's installed)

**Settings > Apps > Dinbox > Uninstall** (Shield and older Android TVs: **Settings > Apps > See all
apps > Dinbox > Uninstall**).

### B4. Download and install Dinbox Reborn

1. Open **Downloader**. If it asks for permission to access files, choose **Allow**.
2. Type the code **4476252** (from [Before you start](#before-you-start-read-this)), then press
   **Go**. (Or type the whole link.)
3. After the download (about 53 MB), choose **Install**, then **Done**. Let Downloader delete the
   downloaded file to free up space.

### B5. Open Dinbox and log in

1. Dinbox is under **Apps** (on Google TV: **Apps > Your apps > See all**).
2. Log in as usual.
3. Start a channel. **Done.** Do the [sound setting](#settings-for-the-best-picture-and-sound) once.

---

## Way C: with a Windows PC (Install-Dinbox.bat)

The PC talks to the TV over your home network and does the install for you. It works for Fire TV
and for Google TV / Android TV / Nvidia Shield.

### C1. Download the files to your PC

1. Open https://github.com/tassadaru/Dinbox-Reborn
2. Press the green **Code** button, then **Download ZIP**.
3. Open your **Downloads** folder, right-click **Dinbox-Reborn-main.zip**, choose **Extract
   All...**, then **Extract**.

   You now have a **Dinbox-Reborn-main** folder with `installer`, `releases` and other folders.
   The app is in `releases`; the installer finds it by itself.

### C2. adb: nothing to do, the installer fetches it

The installer needs a small free tool from Google, **adb**, to talk to the TV. Most PCs don't have
it, so **the first time, the installer asks:**

```
adb (the tool that talks to the TV) is not on this PC yet.
Download it now? (Y/n)
```

Just press **Enter**. It downloads Google's official *platform-tools* (about 8 MB) and checks that
`adb.exe` really is signed by Google. Next time it's already there.

<details>
<summary>No internet on the PC, or the download fails? Do it by hand</summary>

1. Download **SDK Platform-Tools for Windows** from Google:
   https://dl.google.com/android/repository/platform-tools-latest-windows.zip
2. Right-click the ZIP and choose **Extract All...**. You get a **platform-tools** folder.
3. Move the `platform-tools` folder into the `installer` folder, so it looks like this:

   ```
   Dinbox-Reborn-main\
     installer\
       Install-Dinbox.bat
       platform-tools\
         adb.exe        <- must be here
     releases\
       Dinbox-2.6.1-fix13.apk
   ```
</details>

### C3. Turn on debugging on the TV

* **Fire TV:** **Settings > My Fire TV > Developer Options > ADB debugging: ON**. Don't see
  *Developer Options*? Do step **A1** first.
* **Google TV / Android TV:** first make the developer options appear: **Settings > System > About**,
  stay on **Android TV OS build** and press the **middle button 7 times** (*"You are now a
  developer"*). Then **Settings > System > Developer options > USB debugging: ON**.
* **Nvidia Shield:** **Settings > Device Preferences > About**, press **Build** 7 times. Then
  **Settings > Device Preferences > Developer options > Network debugging: ON**.

If a warning appears, choose **OK** or **Turn On**.

### C4. Find the TV's IP address

* **Fire TV:** **Settings > My Fire TV > About > Network**.
* **Google TV / Android TV / Shield:** **Settings > Network & Internet**, then choose the Wi-Fi or
  Ethernet network.

Write down the **IP address**. It looks like `192.168.1.23`.

### C5. Run the installer

1. In the `installer` folder, double-click **Install-Dinbox.bat**.
   * If Windows says *"Windows protected your PC"*, press **More info**, then **Run anyway**. It
     shows because the file came from the internet.
2. A window opens. **Only the first time** it asks about adb (see C2): press **Enter**. Then it asks
   for the TV's IP address: type the IP from C4 and press **Enter**.
3. **Look at the TV.** It asks *"Allow USB debugging?"* (or *"Allow network debugging?"*). Tick
   **Always allow from this computer** and choose **OK** / **Allow**. (Even though it says USB, the
   connection is over the network.)
4. The window shows the TV's model and Android version, then installs. It takes **1–3 minutes**.
5. **If the official Dinbox is installed**, the window asks:
   `Uninstall the current Dinbox and install the fixed one? (y/N)`
   Type **y** and press **Enter**. Any other answer cancels and changes nothing.
6. At **Installed**, Dinbox opens on the TV by itself. Log in and start a channel.
7. Back on the PC, the window says
   `When a live channel is playing, press Enter to check the player`. Press **Enter**.
   * The green message **OK: Dinbox is not using the leaking native player** means all is well.
8. Press **Enter** once more to close the window.

Another TV? Repeat C4 and C5; you only need its IP address.

**Tidy-up (optional):** on the TV, set **ADB debugging** / **USB debugging** / **Network debugging**
back to **OFF**.

---

## Updating to a newer version

A newer version goes **on top of** the old one and **you stay logged in**, with your settings and
favourites.

* **Automatically (usually nothing to do):** when it starts, Dinbox Reborn checks by itself whether a
  new version is out. If so, a window appears: choose **Update**, wait for the download (the
  percentage shows on screen), then press **Install**.
  * **The first time only**, Fire TV asks you to let Dinbox install apps: *Settings > My Fire TV >
    Developer Options > Install unknown apps > Dinbox*: **On**. The window has a button that takes
    you straight there. Fire TV closes Dinbox when you turn it on: open Dinbox again and the update
    carries on by itself.
  * **Later** asks again at the next start; **Skip** doesn't ask again for that version.
* **By hand, on the TV:** open Downloader, type the new version's code or link (the
  [project page](https://github.com/tassadaru/Dinbox-Reborn/blob/main/README.en.md) always shows the
  latest version at the top) and choose **Install**. Nothing to uninstall.
* **With the PC:** download the ZIP again (C1) and run **Install-Dinbox.bat** (C5).

Want to go back to an **older** version? Android won't install a lower version over a higher one,
so: uninstall Dinbox, install the older version and log in again. Every version is in the
[download table](../README.en.md#download). The previous version is **fix11** (code **9482754**);
the longest-tested fallback is **fix2** (code **4700553**, or the link
`https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix2/Dinbox-2.6.1-fix2.apk`).

---

## Settings for the best picture and sound

**Picture:** nothing to set. Dinbox switches the TV to the right rate for each channel by itself
(for example 50 Hz for European channels), so motion is smooth. On Nvidia Shield, Xiaomi Mi Box,
Google TV Streamer and other Android TV boxes it does the same for films.

**Surround sound** (5.1, Dolby) to a soundbar or receiver depends on a device setting. Do it once:

| | Fire TV | Google TV / Android TV / Nvidia Shield |
|---|---|---|
| **Surround / Dolby sound** | *Settings > Display & Sounds > Audio > Surround Sound*: **Best Available** | *Settings > Display & Sound > Advanced sound settings > Surround sound*: **Auto** |
| *Optional, films on Fire TV only:* 23.976 / 24 Hz | *Settings > Display & Sounds > Display > Match Original Frame Rate*: **On** (and *Video Resolution*: **Auto**) | not needed |

The optional row: on Fire TV, the system only lets apps switch the TV to the film rates (23.976 or
24 Hz) while *Match Original Frame Rate* is on. Without it, TV channels work just as well (Dinbox
switches to 50 Hz by itself), and films play at 59.94 Hz.

Only TV speakers or headphones? Leave the sound setting as it is: Dinbox then plays stereo.

---

## Favourites

Favourites live on the TV. On the first start, the ones you already have at the provider are copied
once.

**The TV decides:** what you add or remove is also sent to your provider account at once, and if the
list there differs (another device, the official app), it is rewritten from the TV at the next
start. The provider never changes the favourites on the TV.

| Where | Button | What it does |
|---|---|---|
| Any channel or film list | **OK** | Play (always) |
| Any channel or film list | **Hold OK** (half a second) | A menu: **Play**, **Add to favourites** or **Remove from favourites** |
| Favourites (channels) | **Hold OK** | A menu: **Play**, **Move…**, **Remove**. *Move…* offers: up or down (then keep going with the arrows), first, last, free move (arrows, then OK), automatic order. Works with any remote |
| Favourites (channels) | **Menu ☰** (Fire TV remote) | Change the order: *as in the channel list*, *by name*, *by date added*, *custom* |
| Favourites (channels) | **⏪ / ⏩** (Fire TV remote) | Move the selected channel up or down |

A favourite the provider removed stays 90 days at the end of the list, grey and marked
*unavailable*; if it comes back, it's normal again.

**Backup (from a Windows PC, favourites only):** after steps C1–C4 (ZIP extracted, debugging on, IP
address), double-click `Backup-Favourites.bat` in the `installer` folder and type the TV's IP. The
favourites are saved in `installer\favourites-backup\<date-time>`. To put them back (for example
after a reinstall), double-click `Restore-Favourites.bat`, type the IP and answer **y**; then open
Dinbox.

---

## Did it work?

* Dinbox opens and plays channels and films.
* **The version** shows on the start screen, under the user ID: **Dinbox Reborn 2.6.1-fix13
  (2060170)**. You can also see it in Fire TV **Settings > Applications > Manage Installed
  Applications > Dinbox** or Google TV / Android TV **Settings > Apps > Dinbox**.
* No more slowdowns or freezes after long viewing.
* **Motion is smooth:** when a channel starts, the TV switches to the right rate by itself (for
  example 50 Hz). The screen may go dark for a moment then; some TVs show the rate briefly in a
  corner.
* **If the broadcast stops**, the picture stays on screen with a message and usually comes back by
  itself within a few seconds.
* **Sound:** Dinbox picks the audio track with the most channels your speakers can play (5.1 / Dolby
  with a soundbar or receiver, stereo with the TV's speakers). It never changes the language. The
  track you pick in the audio menu always wins.
* Channels with several languages (e.g. Romanian and English) show them all in the audio menu.
* A channel the main player can't play switches to VLC by itself; the picture may restart once.
* The picture keeps its shape (**Fit**). From the aspect menu you can choose Fit, Zoom, Fill, 16:9 or
  4:3; your choice stays for every channel and film.
* Dinbox doesn't ask for access to photos and media files; it doesn't need it.

---

## Something went wrong?

| What you see | What to do |
|---|---|
| **App not installed** (Downloader) or **INSTALL_FAILED_UPDATE_INCOMPATIBLE** | The official Dinbox is still installed. Uninstall it (A4 / B3) and try again. The PC installer offers to do this for you. |
| **App not installed** when going back to an older version | Android won't install a lower version over a higher one. Uninstall Dinbox first, then install the older version. |
| **There was a problem parsing the package** (Downloader) | The download was incomplete. Delete the file and download it again. |
| Downloader says it **can't install apps** | Allow it: A3 (Fire TV) or B2 (Google TV / Android TV). |
| Downloader shows **404** or a web page instead of downloading | The link has a typo (capital letters matter: `Dinbox-Reborn`, `Dinbox-2.6.1-fix13.apk`). Or use the code **4476252**. |
| The picture stops and *The picture paused… Reconnecting…* appears | The provider interrupted the broadcast or the connection dropped. Nothing to do: Dinbox asks for a fresh link by itself and retries every 3 seconds for a minute. If it still doesn't work, pick another channel or try later. |
| A channel shows a countdown, then *not available right now* | The provider is sending an empty stream on that channel. Try later or another channel. |
| **Could not connect** (PC installer) | Check that debugging is on (C3), the IP is right (C4) and the PC and TV are on the same network. Run the installer again and **look at the TV** for the *Allow debugging* question; if you miss it, the installer gives up after about 30 seconds. |
| **Download failed** (adb) | The PC has no internet, or a firewall or antivirus blocked `dl.google.com`. Do the by-hand steps in C2. |
| **adb.exe is not validly signed by Google** | The download was damaged or changed, so the installer refused it. Run the installer again; if it happens again, do the by-hand steps in C2. |
| **Not found: ...Dinbox-2.6.1-fix13.apk** | Keep the `installer` and `releases` folders together, as they came in the ZIP. Or put `Dinbox-2.6.1-fix13.apk` next to `Install-Dinbox.bat`. |
| The window flashes and closes at once | Check that you extracted the ZIP (C1) and aren't running the installer from inside the ZIP. If it still closes: open the `installer` folder, click the address bar at the top, type `cmd`, press **Enter**, then type `Install-Dinbox.bat` and press **Enter**. The window then stays open and you can read the error. |
| Red message **WARNING: native MediaPlayer session(s)** | Close Dinbox completely (Fire TV: **Settings > Applications > Manage Installed Applications > Dinbox > Force stop**; Google TV: **Settings > Apps > Dinbox > Force stop**), open it again, start a channel and check again. |
| Motion isn't smooth on a TV channel | Please report it (which channel, which device). Dinbox should switch the TV to the channel's rate by itself. |
| Films on Fire TV play at 59.94 Hz | That's normal without the optional *Match Original Frame Rate* setting (see [Settings](#settings-for-the-best-picture-and-sound)). |
| The soundbar still shows stereo / PCM | Turn on surround sound in the device settings (see [Settings](#settings-for-the-best-picture-and-sound)). Many channels only broadcast stereo; then stereo is right. |
| Sound out of sync with the picture, or no sound on a channel | Please report it (which channel, which device). Meanwhile try another channel or the previous version **fix11** (see [Update](#updating-to-a-newer-version)). |

The PC installer saves a log of every run in `installer\logs\`. It's useful if you ask someone for
help.

---

## Going back to the official Dinbox

* **On the TV:** uninstall Dinbox (A4 / B3). Then install the official Dinbox the way you first did
  and log in.
* **With the PC:** put the official Dinbox 2.6.1 APK in the `installer` folder, named
  **Dinbox-2.6.1-original.apk**. Double-click **Restore-Original-Dinbox.bat**, type the IP and answer
  **y**. This repository doesn't contain the official APK.

Note: the official version brings back the problems Dinbox Reborn fixes (the memory leak, black
screens, stutter).

---

## Questions

**Is my account or password in this app?** No. The app contains no account data. You log in with
your own account, exactly as in the official app.

**Does it update itself?** Yes. When it starts, it checks GitHub for a new Dinbox Reborn version and
offers it to you; you decide whether to install it. Official Dinbox updates won't install over it.
What each version brings is in the [version history](../README.en.md#version-history).

**Which devices does it work on?** Any Fire TV Stick, Fire TV Cube and Fire TV television with Fire
OS 3 to 8, and Google TV, Nvidia Shield, Xiaomi Mi Box and other Android TV boxes with Android 4.2 or
newer.

**Is it safe?** Every change is public in this repository (see
[`../docs/TECHNICAL.md`](../docs/TECHNICAL.md)) and anyone can rebuild the app with
[`../scripts/build.sh`](../scripts/build.sh). It's still an unofficial version, which you use at
your own risk.

---

## Little dictionary

* **APK:** an Android app file, like an `.exe` on Windows. *Dinbox-2.6.1-fix13.apk* is the app.
* **Downloader:** a free app that downloads a file from a link and installs it.
* **Downloader code:** a short number (e.g. **4476252**) that, typed in Downloader, opens a long
  link. The codes are made with the AFTVnews service (aftv.news).
* **Sideloading:** installing an app from a file instead of from the app store. That's what
  Downloader does here.
* **Unknown sources / Install unknown apps:** the setting that lets an app (Downloader or Dinbox)
  install other apps.
* **Developer options:** a hidden settings menu; it appears after you press the device name or build
  number 7 times.
* **IP address:** the TV's number on your home network, e.g. `192.168.1.23`. The PC installer needs
  it to find the TV.
* **adb / debugging:** the way a PC can install apps on the TV over the network. Only needed for
  Way C; you can turn it off afterwards.
* **Frame rate / refresh rate:** how many pictures per second the channel has, and how many the TV
  shows. European TV has 25 or 50, so the TV should run at 50 Hz; films have 23.976 or 24. Dinbox
  matches them by itself.
* **ExoPlayer / VLC:** the two players in Dinbox. ExoPlayer plays almost everything; VLC takes over
  by itself for channels ExoPlayer can't play.
* **Passthrough / Dolby / 5.1:** surround sound sent untouched to a soundbar or receiver, which plays
  it on all the speakers.
