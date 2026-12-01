# Windows installer

Installs Dinbox 2.6.1-fix2 on a Fire TV or Fire Stick over your home network.

1. Download [Android platform-tools for Windows](https://developer.android.com/tools/releases/platform-tools)
   and unzip it so that `platform-tools\adb.exe` sits next to these scripts. Alternatively, put
   `adb.exe` on your PATH.
2. On the TV: **Settings > My Fire TV > Developer options > ADB debugging = ON**. If there are no
   Developer options, go to *Settings > My Fire TV > About* and click the device name 7 times.
3. Find the TV's IP address: **Settings > My Fire TV > About > Network**.
4. Double-click **Install-Dinbox.bat**, type the IP, and accept *Allow USB debugging* on the TV.

What the installer does:
* Shows the model and Fire OS version.
* Installs `Dinbox-2.6.1-fix2.apk`, which it looks for next to the scripts or in `..\releases\`.
* If the vendor's original Dinbox is installed (different signature), it **asks before
  uninstalling it**. You will log in again afterwards.
* Starts Dinbox. Once a channel is playing, press Enter and it checks that ExoPlayer is in use.

A log of each run is written to `logs\`.

**Undo:** `Restore-Original-Dinbox.bat` reinstalls the original 2.6.1. Put the original APK next
to the script as `Dinbox-2.6.1-original.apk`; it is not included in this repository.
