# How to install Dinbox Reborn: a step-by-step guide for beginners

This guide installs **Dinbox Reborn** (Dinbox 2.6.1-fix8, the latest version) on an Amazon **Fire TV Stick**,
**Fire TV Cube** or **Fire TV smart TV** (Toshiba, Insignia, Omni, ...).
No technical knowledge is needed; just follow the steps in order.

There are two ways to do it. Pick one:

| | Way A: on the TV only | Way B: with a Windows PC |
|---|---|---|
| You need | Just the TV remote | A Windows PC on the same Wi-Fi/network as the TV (the installer downloads everything else it needs) |
| Difficulty | Easy | Easy, with a few more steps |
| Time | About 10 minutes | About 15 minutes |
| Best for | One TV | Several TVs, or if you like typing more than using the remote |

---

## Before you start: read this

**You will need your Dinbox login** (username and password, or whatever you normally use to sign
in to Dinbox).

* This version is signed differently from the official Dinbox. So **if the official Dinbox is
  already on your TV, it has to be uninstalled first**, and you will log in again afterwards.
  Your Dinbox account and subscription are not affected; only the app on the TV is replaced.
* If you already have an earlier *Dinbox Reborn* build, the new one installs on top and you stay
  logged in.

---

## Way A: on the TV only (with the Downloader app)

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
2. In the address box, type this link exactly:

   ```
   https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix8/Dinbox-2.6.1-fix8.apk
   ```

   Tip: the on-screen keyboard is slow. Type carefully, then press **Go**.

   If fix8 gives you trouble, use the older version fix2 instead (uninstall fix8 first):
   `https://github.com/tassadaru/Dinbox-Reborn/releases/download/v2.6.1-fix2/Dinbox-2.6.1-fix2.apk`
3. Wait for the download to finish (about 81 MB). An install screen appears. Choose **Install**.
4. When it says *App installed*, choose **Done**. Downloader may offer to **Delete** the
   downloaded file; say **Delete** to free up space. The app stays installed.

### A6. Open Dinbox and log in

1. Find **Dinbox** under **Your Apps & Channels**, or press and hold **Home** and choose **Apps**.
2. Log in as usual.
3. If Dinbox asks for access to *photos and media*, choose **Deny**. It doesn't need it.
4. Start a channel. **You're done.**

**Optional tidy-up:** **Settings > My Fire TV > Developer Options > Install unknown apps >
Downloader > OFF**. You can turn it back on when you need it.

---

## Way B: with a Windows PC (Install-Dinbox.bat)

The PC talks to the TV over your home network and does the installing for you.

### B1. Download the files to your PC

1. Open https://github.com/tassadaru/Dinbox-Reborn
2. Click the green **Code** button, then **Download ZIP**.
3. Open your **Downloads** folder, right-click **Dinbox-Reborn-main.zip**, and choose
   **Extract All...**, then **Extract**.

   You now have a folder **Dinbox-Reborn-main** containing `installer`, `releases` and so on.
   The app itself is in `releases`; the installer finds it automatically.

### B2. adb: nothing to do, the installer fetches it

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
       Dinbox-2.6.1-fix8.apk
   ```
</details>

### B3. Turn on ADB debugging on the TV

1. On the TV: **Settings > My Fire TV > Developer Options**. If you don't see *Developer
   Options*, do step **A1** above first.
2. Switch **ADB debugging** **ON**. If a warning appears, choose **Turn On** or **OK**.

### B4. Find the TV's IP address

1. On the TV: **Settings > My Fire TV > About > Network**.
2. Write down the **IP Address**. It looks like `192.168.1.23`.

### B5. Run the installer

1. In the `installer` folder, double-click **Install-Dinbox.bat**.
   * If Windows shows *"Windows protected your PC"*, click **More info**, then **Run anyway**.
     This happens because the file was downloaded from the internet.
2. A blue or black window opens. **The first time only**, it offers to download adb (see B2):
   press **Enter**. Then it asks `Fire TV / Fire Stick IP address`. Type the IP from step B4
   and press **Enter**.
3. **Look at the TV.** A box appears: *"Allow USB debugging?"*. Tick **Always allow from this
   computer** and choose **OK**. (Even though it says USB, this is the network connection.)
4. The window shows your TV model and Fire OS version, then starts installing. This takes
   **1–3 minutes**.
5. **If the official Dinbox is installed**, the window asks:
   `Uninstall the current Dinbox and install the fixed one? (y/N)`
   Type **y** and press **Enter**. Typing anything else cancels, and nothing is changed.
6. When it says **Installed**, Dinbox opens on the TV by itself. Log in, choose **Deny** for the
   photos/media question, and start a live channel.
7. Back on the PC, the window says
   `When a live channel is playing, press Enter to check the player`. Press **Enter**.
   * Green **OK: Dinbox is using ExoPlayer** means everything worked.
8. Press **Enter** once more to close the window.

Repeat B4 and B5 for each extra TV; you only need the new TV's IP address.

**Optional tidy-up:** on the TV, switch **ADB debugging** back **OFF**.

---

## Did it work?

* Dinbox opens and plays channels as before.
* Version check: **Settings > Applications > Manage Installed Applications > Dinbox** shows
  version **2.6.1-fix8**.
* No more slowdowns or crashes after long viewing.
* If the stream drops, the picture comes back by itself within a few seconds to half a minute,
  instead of staying black until you change channel.
* The TV switches to the channel's own refresh rate (50 Hz for European channels) if its
  frame-rate setting is on. Fire TV: *Settings > Display & Sounds > Display > Match Original Frame
  Rate*. Google TV: *Match content frame rate*.
* With a soundbar or AV receiver, 5.1 channels arrive as *Dolby Digital* / *DD+* / *Atmos*
  instead of stereo. For that, set *Settings > Display & Sounds > Audio > Surround Sound* to
  *Best Available* (Fire TV), or *Surround sound formats* to *Automatic* (Google TV).
  When a channel has both a stereo and a 5.1 track in the same language, the 5.1 one is picked
  automatically a few seconds after the channel starts. If 5.1 only exists in another language
  (e.g. the English original), choose that track in Dinbox's audio menu.

---

## Something went wrong?

| What you see | What to do |
|---|---|
| **Could not connect** (PC installer) | Check that ADB debugging is **ON** (B3), the IP is right (B4), and the PC and TV are on the same network. Run the installer again and **watch the TV** for the *Allow USB debugging* box. If you missed it, the installer waits about 30 seconds and gives up; just run it again. |
| **Download failed** (adb) | The PC is offline, or a firewall or antivirus blocked `dl.google.com`. Do the manual steps under B2 (*Do it by hand*). |
| **adb.exe is not validly signed by Google** | The download was damaged or tampered with, so the installer refused it. Run the installer again. If it repeats, do the manual steps under B2. |
| **Not found: ...Dinbox-2.6.1-fix8.apk** | Keep the `installer` and `releases` folders together, as they came in the ZIP. Or put `Dinbox-2.6.1-fix8.apk` right next to `Install-Dinbox.bat`. |
| **App not installed** (Downloader) or **INSTALL_FAILED_UPDATE_INCOMPATIBLE** | The official Dinbox is still installed. Uninstall it (A4), then try again. The PC installer offers to do this for you. |
| **There was a problem parsing the package** (Downloader) | The download was incomplete. Delete it and download again; check the link is typed exactly. |
| Downloader says it **can't install apps** | Step A3: turn on *Install unknown apps* for Downloader. |
| The window flashes and closes immediately | Make sure you extracted the ZIP (B1) and are not running it from inside the ZIP. If it still closes, open the `installer` folder, click the address bar at the top, type `cmd` and press **Enter**, then type `Install-Dinbox.bat` and press **Enter**. The window then stays open, so you can read the error. |
| Red **WARNING: native MediaPlayer session(s)** | Close Dinbox completely (**Settings > Applications > Manage Installed Applications > Dinbox > Force stop**), open it again, start a channel, and check again. |
| The picture goes black for a few seconds, then comes back | That's normal. It is the stream link being refreshed or the auto-reconnect doing its job. |

A log of each PC installer run is saved in `installer\logs\`. It is useful if you need to ask
someone for help.

---

## Going back to the official Dinbox

* **On the TV:** **Settings > Applications > Manage Installed Applications > Dinbox >
  Uninstall**. Then install the official Dinbox the way you did originally, and log in.
* **With the PC:** put the official Dinbox 2.6.1 APK into the `installer` folder, named
  **Dinbox-2.6.1-original.apk**. Then double-click **Restore-Original-Dinbox.bat**, type the IP,
  and answer **y**. This repository does not include the official APK.

Note: the official version brings back the memory leak this build fixes.

---

## Questions

**Is my account or login stored in this app?** No. The app contains no account data. You log in
with your own account, exactly as with the official app.

**Will it update itself?** No. Updates from the official Dinbox won't install over this version.
If a newer *Dinbox Reborn* is released, install it the same way: it goes on top and keeps your
login.

**Which devices does it work on?** Every Fire TV Stick, Fire TV Cube and Fire TV smart TV from
Fire OS 3 up to Fire OS 8, and most Android TV boxes running Android 4.2 or newer.

**Is it safe?** The changes are small and fully published in this repository (see
[`../docs/TECHNICAL.md`](../docs/TECHNICAL.md)), and you can rebuild the app yourself with
[`../scripts/build.sh`](../scripts/build.sh). It is still an unofficial build, so use it at your
own risk.
