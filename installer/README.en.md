[Română](README.md) · **English**

# How to install Dinbox Reborn: a step-by-step guide for beginners

This guide installs **Dinbox Reborn** (Dinbox 2.6.1-fix12, the latest version) on:

* an Amazon **Fire TV Stick**, **Fire TV Cube** or **Fire TV smart TV** (Toshiba, Insignia, Omni, ...), or
* a **Google TV / Android TV** device: Chromecast with Google TV, Google TV Streamer, **Nvidia
  Shield**, Sony / Philips / TCL / Hisense Android TVs, Android TV boxes.

No technical knowledge is needed; just follow the steps in order. Words you may not know are
explained in the [little dictionary](#little-dictionary) at the end.

## Which way should I use?

| You have... | Use |
|---|---|
| A Fire TV (stick, cube or TV) and just the remote | **[Way A](#way-a-fire-tv-on-the-tv-only)**, about 10 minutes |
| A Google TV / Android TV / Nvidia Shield and just the remote | **[Way B](#way-b-google-tv--android-tv--nvidia-shield-on-the-tv-only)**, about 10 minutes |
| A Windows PC on the same Wi-Fi/network, or several TVs to do | **[Way C](#way-c-with-a-windows-pc-install-dinboxbat)**, about 15 minutes (works for both kinds of TV) |
| Dinbox Reborn already, and you want the new version | **[Updating](#updating-to-a-newer-version)**, about 3 minutes |

---

## Before you start: read this

**You will need your Dinbox login** (username and password, or whatever you normally use to sign
in to Dinbox).

* This version is signed differently from the official Dinbox. So **if the official Dinbox is
  already on your TV, it has to be uninstalled first**, and you will log in again afterwards.
  Your Dinbox account and subscription are not affected; only the app on the TV is replaced.
* If you already have an earlier *Dinbox Reborn* build, the new one installs on top and you stay
  logged in.

**The Downloader code** (you will type it in Way A or B): **4686929**
It's a number, so it's quick to type with the remote, or say it with the voice remote. In
Downloader it opens this download link, which you can also type in full if the code doesn't work:

```
https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix12/Dinbox-2.6.1-fix12.apk
```

Codes for older versions are in the [download table](../README.en.md#download).

---

## Way A: Fire TV, on the TV only

### A1. Turn on Developer Options

Newer Fire TVs hide this menu.

1. On the Fire TV home screen, go to **Settings** (the gear icon on the right).
2. Open **My Fire TV**.
3. If you see **Developer Options**, skip to step A2.
4. If not, open **About**. Highlight the first line, which is your device's name (for example
   *Fire TV Stick 4K*). Press the **middle (Select) button 7 times**. A message says
   *"You are now a developer"*.
5. Press **Back**. **Developer Options** now appears under *My Fire TV*.

### A2. Install the Downloader app

1. Go back to the home screen and choose **Find** (the magnifying glass), then **Search**.
2. Type **Downloader**, choose the orange **Downloader** app (by AFTVnews), and press **Get** or
   **Download**. It's free.

### A3. Allow Downloader to install apps

1. **Settings > My Fire TV > Developer Options**
2. Open **Install unknown apps**, find **Downloader**, and switch it **ON**.
   On older Fire TVs this setting is called **Apps from Unknown Sources**. Turn it **ON**.

### A4. Remove the official Dinbox (only if it's installed)

1. **Settings > Applications > Manage Installed Applications > Dinbox**
2. Choose **Uninstall** and confirm.

Skip this step if you already have Dinbox Reborn, or don't have Dinbox at all.

### A5. Download and install Dinbox Reborn

1. Open **Downloader**. If it asks for permission to access files, choose **Allow**.
2. In the address box, type the code **4686929** (from [Before you start](#before-you-start-read-this)),
   then press **Go**. (Or type the full download link.)
3. Wait for the download to finish (about 81 MB). An install screen appears. Choose **Install**.
4. When it says *App installed*, choose **Done**. Downloader may offer to **Delete** the
   downloaded file; say **Delete** to free up space. The app stays installed.

### A6. Open Dinbox and log in

1. Find **Dinbox** under **Your Apps & Channels**, or press and hold **Home** and choose **Apps**.
2. Log in as usual.
3. Start a channel. **You're done.** Now do the [settings for the best picture and sound](#settings-for-the-best-picture-and-sound).

**Optional tidy-up:** **Settings > My Fire TV > Developer Options > Install unknown apps >
Downloader > OFF**. You can turn it back on when you need it.

---

## Way B: Google TV / Android TV / Nvidia Shield, on the TV only

The menu names below are for Google TV; other Android TVs use very similar ones. If a name is a
little different on your TV, look for the closest match.

### B1. Install the Downloader app

1. On the home screen, open **Apps** (or the **Google Play Store**).
2. Search for **Downloader**, choose the orange **Downloader** app by AFTVnews, and **Install**
   it. It's free.

### B2. Allow Downloader to install apps

* **Google TV** (Chromecast with Google TV, Google TV Streamer, newer Sony/TCL/Hisense):
  **Settings > Apps > Security & restrictions > Unknown sources > Downloader: ON**.
* **Nvidia Shield and older Android TVs:** **Settings > Device Preferences > Security &
  restrictions > Unknown sources > Downloader: ON**.
* If your TV asks the first time Downloader tries to install something, choose **Settings** and
  switch **Allow from this source** on.

### B3. Remove the official Dinbox (only if it's installed)

**Settings > Apps > Dinbox > Uninstall** (Shield / older Android TV: **Settings > Apps > See all
apps > Dinbox > Uninstall**).

### B4. Download and install Dinbox Reborn

1. Open **Downloader**. If it asks for permission to access files, choose **Allow**.
2. Type the code **4686929** (from [Before you start](#before-you-start-read-this)), then press
   **Go**. (Or type the full download link.)
3. When the download finishes (about 81 MB), choose **Install**, then **Done**. Let Downloader
   delete the downloaded file to free up space.

### B5. Open Dinbox and log in

1. Dinbox is under **Apps** (on Google TV: **Apps > Your apps > See all**).
2. Log in as usual.
3. Start a channel. **You're done.** Now do the [settings for the best picture and sound](#settings-for-the-best-picture-and-sound).

---

## Way C: with a Windows PC (Install-Dinbox.bat)

The PC talks to the TV over your home network and does the installing for you. It works for Fire
TV and for Google TV / Android TV / Nvidia Shield.

### C1. Download the files to your PC

1. Open https://github.com/tassadaru/Dinbox-Reborn
2. Click the green **Code** button, then **Download ZIP**.
3. Open your **Downloads** folder, right-click **Dinbox-Reborn-main.zip**, and choose
   **Extract All...**, then **Extract**.

   You now have a folder **Dinbox-Reborn-main** containing `installer`, `releases` and so on.
   The app itself is in `releases`; the installer finds it automatically.

### C2. adb: nothing to do, the installer fetches it

The installer needs a small free tool from Google called **adb** to talk to the TV. Most PCs
don't have it. **The first time you run the installer, it asks:**

```
adb (the tool that talks to the TV) is not on this PC yet.
Download it now? (Y/n)
```

Just press **Enter**. It downloads Google's official *platform-tools* (about 8 MB) into the
`installer` folder and checks that `adb.exe` is genuinely signed by Google. Next time it is
already there.

<details>
<summary>No internet on the PC, or the download fails? Do it by hand</summary>

1. Download **SDK Platform-Tools for Windows** from Google:
   https://dl.google.com/android/repository/platform-tools-latest-windows.zip
2. Right-click the ZIP and choose **Extract All...**. This gives you a folder named
   **platform-tools**.
3. Move the `platform-tools` folder into the `installer` folder, so that you have:

   ```
   Dinbox-Reborn-main\
     installer\
       Install-Dinbox.bat
       platform-tools\
         adb.exe        <- this must be here
     releases\
       Dinbox-2.6.1-fix12.apk
   ```
</details>

### C3. Turn on debugging on the TV

* **Fire TV:** **Settings > My Fire TV > Developer Options > ADB debugging: ON**. If you don't see
  *Developer Options*, do step **A1** first.
* **Google TV / Android TV:** first make Developer options appear: **Settings > System > About**,
  highlight **Android TV OS build** and press the **middle button 7 times** (*"You are now a
  developer"*). Then **Settings > System > Developer options > USB debugging: ON**.
* **Nvidia Shield:** **Settings > Device Preferences > About**, press **Build** 7 times. Then
  **Settings > Device Preferences > Developer options > Network debugging: ON**.

If a warning appears, choose **OK** / **Turn On**.

### C4. Find the TV's IP address

* **Fire TV:** **Settings > My Fire TV > About > Network**.
* **Google TV / Android TV / Shield:** **Settings > Network & Internet**, then select your Wi-Fi
  or Ethernet network.

Write down the **IP address**. It looks like `192.168.1.23`.

### C5. Run the installer

1. In the `installer` folder, double-click **Install-Dinbox.bat**.
   * If Windows shows *"Windows protected your PC"*, click **More info**, then **Run anyway**.
     This happens because the file was downloaded from the internet.
2. A blue or black window opens. **The first time only**, it offers to download adb (see C2):
   press **Enter**. Then it asks for the TV's IP address. Type the IP from step C4 and press
   **Enter**.
3. **Look at the TV.** A box appears: *"Allow USB debugging?"* (or *"Allow network debugging?"*).
   Tick **Always allow from this computer** and choose **OK** / **Allow**. (Even though it may say
   USB, this is the network connection.)
4. The window shows your TV model and Android version, then starts installing. This takes
   **1–3 minutes**.
5. **If the official Dinbox is installed**, the window asks:
   `Uninstall the current Dinbox and install the fixed one? (y/N)`
   Type **y** and press **Enter**. Typing anything else cancels, and nothing is changed.
6. When it says **Installed**, Dinbox opens on the TV by itself. Log in and start a live channel.
7. Back on the PC, the window says
   `When a live channel is playing, press Enter to check the player`. Press **Enter**.
   * Green **OK: Dinbox is not using the leaking native player** means everything worked.
8. Press **Enter** once more to close the window.

Repeat C4 and C5 for each extra TV; you only need the new TV's IP address.

**Optional tidy-up:** on the TV, switch **ADB debugging** / **USB debugging** / **Network
debugging** back **OFF**.

---

## Updating to a newer version

Already have Dinbox Reborn? A newer version installs **on top**, and you **stay logged in**:

* **Automatically (from fix11):** Dinbox Reborn checks GitHub by itself, first thing when it starts. When a
  new version is out, a window appears on the start screen: choose **Actualizează / Update**, wait
  for the download (the percentage shows in the middle of the screen), then press **Install**. The
  first time, Fire TV may ask you to allow installing for Dinbox: *Settings > My Fire TV >
  Developer Options > Install unknown apps > Dinbox*: **On** (the window has a button that opens
  the settings). Fire TV closes Dinbox when you turn it on: open Dinbox again and the update carries
  on by itself. **Mai târziu / Later**
  asks again at the next start; **Sari peste / Skip** never asks again for that version.

* **On the TV:** open Downloader and type the new version's code or link (the [project page](https://github.com/tassadaru/Dinbox-Reborn)
  always shows the latest one at the top), then **Install**. You don't uninstall anything.
* **With the PC:** download the ZIP again (C1) and run **Install-Dinbox.bat** (C5).

Going back to an **older** Dinbox Reborn version is different: Android refuses to install a lower
version on top, so uninstall Dinbox first, install the older one, and log in again. All older
versions are listed on the [project page](https://github.com/tassadaru/Dinbox-Reborn/blob/main/README.en.md#download).
The long-tested fallback is **fix2**: Downloader code **4700553**, or the link
`https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix2/Dinbox-2.6.1-fix2.apk`

---

## Settings for the best picture and sound

Do this once. The app asks the TV for the right refresh rate and the best sound, but your
device's own settings decide whether it is allowed.

| | Fire TV | Google TV / Android TV / Nvidia Shield |
|---|---|---|
| **Refresh rate follows the channel** (smooth motion, 50 Hz for European channels) | *Settings > Display & Sounds > Display > Match Original Frame Rate*: **On** | *Settings > Display & Sound > Advanced display settings > Match content frame rate*: **Seamless only** or **Always** (Shield: *Match content frame rate*) |
| **Surround sound / Dolby** to a soundbar or receiver | *Settings > Display & Sounds > Audio > Surround Sound*: **Best Available** | *Settings > Display & Sound > Advanced sound settings > Surround sound*: **Auto** |

Only TV speakers or headphones? Leave the sound setting as it is: the app then plays stereo.

---

## Favourites

Favourites are kept on the TV. At the first start, the ones you already have with the provider are
copied once.

**The TV decides:** what you add or remove is sent to your provider account at once, and if the
provider's list differs (another device, the official app), it is overwritten from the TV at the next
start. The provider never changes the TV's favourites.

| Where | Button | What it does |
|---|---|---|
| Any channel or film list | **OK** | Plays (always) |
| Any channel or film list | **Hold OK** (about half a second) | A menu: **Play**, **Add to favourites** or **Remove from favourites** (whichever applies) |
| Favorites (channels) | **Hold OK** | A menu: **Play**, **Move…** (Up or Down then keep moving with the arrows, To the top, To the bottom, Free move with the arrows and OK = done, Sort: list / name / date / custom; works whether Favorites is a list or a grid of tiles), **Remove**. Works with any remote (Xiaomi Mi Box, Google TV Streamer, ...) |
| Favorites (channels) | **Menu ☰** (Fire TV remote) | Switches the order: *as in the channel list*, *by name*, *by date added*, *custom* |
| Favorites (channels) | **⏪ / ⏩** (Fire TV remote) | Moves the highlighted channel up / down |

A favourite the provider removed stays at the end of the list for 90 days, greyed out and marked
*unavailable*; if it comes back, it turns normal again.

**Backup (from a Windows PC, favourites only):** after steps C1–C4 (ZIP extracted, debugging on,
IP address), double-click `Backup-Favourites.bat` in the `installer` folder and type the TV's IP.
The favourites are saved in `installer\favourites-backup\<date-time>`. To put them back (for
example after reinstalling), double-click `Restore-Favourites.bat`, type the IP and answer **y**;
then open Dinbox.

---

## Did it work?

* Dinbox opens and plays channels as before.
* Version check: Fire TV **Settings > Applications > Manage Installed Applications > Dinbox**;
  Google TV / Android TV **Settings > Apps > Dinbox**. It shows version **2.6.1-fix12**. The version is also shown on the start screen, under the user ID.
* No more slowdowns or crashes after long viewing.
* If the stream drops, the picture comes back by itself within a few seconds to half a minute,
  instead of staying black until you change channel.
* The TV switches to the channel's own refresh rate (50 Hz for European channels) if its
  frame-rate setting is on (see the settings above). Some TVs show this briefly in a corner.
* Sound: a few seconds after a channel starts, the app picks the audio track with the most
  channels your speakers can actually play: 5.1 / Dolby with a surround soundbar or receiver,
  stereo with TV speakers. It never switches the language. If you pick a track yourself in
  Dinbox's audio menu, your choice wins.
* A channel that the main player can't play (for example Eurosport 4K) switches to the second
  player (VLC) by itself; you may see the picture restart once. It then has sound as usual.
* Channels with several audio tracks (e.g. Romanian and English) list all of them in Dinbox's
  sound / audio menu, so you can always switch.
* The picture keeps its shape (**Fit**) by default. Dinbox's aspect-ratio menu offers Fit, Zoom,
  Fill (stretch), 16:9 and 4:3; your choice stays for every channel and VOD.
* Dinbox doesn't ask for access to photos and media any more; it doesn't need it.

---

## Something went wrong?

| What you see | What to do |
|---|---|
| **App not installed** (Downloader) or **INSTALL_FAILED_UPDATE_INCOMPATIBLE** | The official Dinbox is still installed. Uninstall it (A4 / B3), then try again. The PC installer offers to do this for you. |
| **App not installed** when going back to an older version | Android doesn't install a lower version on top. Uninstall Dinbox first, then install the older one. |
| **There was a problem parsing the package** (Downloader) | The download was incomplete. Delete it and download again; check the link is typed exactly. |
| Downloader says it **can't install apps** | Allow it: A3 (Fire TV) or B2 (Google TV / Android TV). |
| Downloader shows **404** or a web page instead of downloading | The link has a typo (capital letters matter: `Dinbox-Reborn`, `Dinbox-2.6.1-fix12.apk`). Or use the code **4686929**. |
| The picture stops and the message *The picture paused… Reconnecting…* appears | The provider interrupted the broadcast or the connection dropped. You don't need to do anything: Dinbox Reborn (from fix12) asks for a fresh link by itself and retries every 3 seconds for up to a minute; the picture comes back where the channel is now. If it still doesn't work after a minute, pick another channel or come back later. |
| **Could not connect** (PC installer) | Check that debugging is **ON** (C3), the IP is right (C4), and the PC and TV are on the same network. Run the installer again and **watch the TV** for the *Allow debugging* box. If you missed it, the installer waits about 30 seconds and gives up; just run it again. |
| **Download failed** (adb) | The PC is offline, or a firewall or antivirus blocked `dl.google.com`. Do the manual steps under C2 (*Do it by hand*). |
| **adb.exe is not validly signed by Google** | The download was damaged or tampered with, so the installer refused it. Run the installer again. If it repeats, do the manual steps under C2. |
| **Not found: ...Dinbox-2.6.1-fix12.apk** | Keep the `installer` and `releases` folders together, as they came in the ZIP. Or put `Dinbox-2.6.1-fix12.apk` right next to `Install-Dinbox.bat`. |
| The window flashes and closes immediately | Make sure you extracted the ZIP (C1) and are not running it from inside the ZIP. If it still closes, open the `installer` folder, click the address bar at the top, type `cmd` and press **Enter**, then type `Install-Dinbox.bat` and press **Enter**. The window then stays open, so you can read the error. |
| Red **WARNING: native MediaPlayer session(s)** | Close Dinbox completely (Fire TV: **Settings > Applications > Manage Installed Applications > Dinbox > Force stop**; Google TV: **Settings > Apps > Dinbox > Force stop**), open it again, start a channel, and check again. |
| The picture goes black for a few seconds, then comes back | That's normal. It is the stream link being refreshed or the auto-reconnect doing its job. |
| The TV stays at 60 Hz | Turn on the frame-rate setting (see [Settings](#settings-for-the-best-picture-and-sound)). |
| The soundbar still shows stereo / PCM | Turn on surround in the TV settings (see [Settings](#settings-for-the-best-picture-and-sound)). Many channels only broadcast stereo; then stereo is right. |
| Sound out of sync with the picture, or no sound on a channel | Please report it (which channel, which device). Meanwhile try another channel, or install the fallback **fix2** (see [Updating](#updating-to-a-newer-version)). |

A log of each PC installer run is saved in `installer\logs\`. It is useful if you need to ask
someone for help.

---

## Going back to the official Dinbox

* **On the TV:** uninstall Dinbox (A4 / B3). Then install the official Dinbox the way you did
  originally, and log in.
* **With the PC:** put the official Dinbox 2.6.1 APK into the `installer` folder, named
  **Dinbox-2.6.1-original.apk**. Then double-click **Restore-Original-Dinbox.bat**, type the IP,
  and answer **y**. This repository does not include the official APK.

Note: the official version brings back the problems this build fixes (memory leak, black screens).

---

## Questions

**Is my account or login stored in this app?** No. The app contains no account data. You log in
with your own account, exactly as with the official app.

**Will it update itself?** No. Updates from the official Dinbox won't install over this version.
If a newer *Dinbox Reborn* is released, install it the same way: it goes on top and keeps your
login. What changed in each version is in the [version history](../README.en.md#version-history).

**Which devices does it work on?** Every Fire TV Stick, Fire TV Cube and Fire TV smart TV from
Fire OS 3 up to Fire OS 8, Google TV, Nvidia Shield, and Android TV boxes running Android 4.2 or
newer.

**Is it safe?** The changes are published in full in this repository (see
[`../docs/TECHNICAL.md`](../docs/TECHNICAL.md)), and you can rebuild the app yourself with
[`../scripts/build.sh`](../scripts/build.sh). It is still an unofficial build, so use it at your
own risk.

---

## Little dictionary

* **APK:** an Android app file, like a `.exe` on Windows. *Dinbox-2.6.1-fix12.apk* is the app.
* **Sideloading:** installing an app from a file instead of from the app store. That's what
  Downloader does here.
* **Downloader:** a free app that downloads a file from a link and installs it.
* **Unknown sources / Install unknown apps:** the TV setting that allows an app (Downloader) to
  install other apps.
* **Developer options:** a hidden settings menu; it appears after you press the device name or
  build number 7 times.
* **IP address:** the TV's number on your home network, like `192.168.1.23`. The PC installer
  needs it to find the TV.
* **adb / debugging:** the way a PC can install apps on the TV over the network. Only needed for
  Way C; you can switch it off afterwards.
* **Frame rate / refresh rate:** how many pictures per second. European TV is 25/50, so the TV
  should run at 50 Hz for smooth motion.
* **Passthrough / Dolby / 5.1:** surround sound sent untouched to a soundbar or receiver, which
  then plays it on all its speakers.
