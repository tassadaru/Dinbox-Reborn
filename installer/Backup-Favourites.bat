@echo off
rem Dinbox Reborn (fix11+): saves the favourites from the TV to this PC (favourites only: no login, no other settings).
rem Salveaza favoritele de pe televizor pe acest PC (doar favoritele: fara autentificare, fara alte setari).
setlocal
cd /d "%~dp0"
set "ADB=platform-tools\adb.exe"
if not exist "%ADB%" set "ADB=..\platform-tools\adb.exe"
if not exist "%ADB%" (
  echo adb nu a fost gasit / adb not found: pune folderul platform-tools langa acest script / put platform-tools next to this script.
  pause & exit /b 1
)
set "IP="
if exist device-ip.txt set /p IP=<device-ip.txt
if "%IP%"=="" set /p IP=Adresa IP a televizorului / TV IP address: 
"%ADB%" connect %IP%:5555 >nul
"%ADB%" -s %IP%:5555 get-state >nul 2>&1 || (
  echo Nu ma pot conecta la %IP% / Can't connect to %IP%. Verifica ADB debugging pe televizor / Check ADB debugging on the TV.
  pause & exit /b 1
)
for /f %%t in ('powershell -NoProfile -Command "Get-Date -Format yyyyMMdd-HHmmss"') do set "TS=%%t"
set "OUT=favourites-backup\%TS%"
mkdir "%OUT%"
"%ADB%" -s %IP%:5555 exec-out content read --uri content://tv.dinboxtv.stb.dinboxfix/store > "%OUT%\store.json"
"%ADB%" -s %IP%:5555 exec-out content read --uri content://tv.dinboxtv.stb.dinboxfix/thumbs > "%OUT%\thumbs.bin"
findstr /b /c:"{" "%OUT%\store.json" >nul || (
  echo.
  echo Backup esuat / Backup failed. Dinbox Reborn fix11 sau mai nou trebuie sa fie instalat / Dinbox Reborn fix11 or newer must be installed.
  type "%OUT%\store.json"
  pause & exit /b 1
)
findstr /b /c:"DFT1" "%OUT%\thumbs.bin" >nul || del "%OUT%\thumbs.bin"
echo.
echo Gata / Done: favoritele sunt salvate in / favourites saved in  %CD%\%OUT%
echo Pentru a le pune inapoi: Restore-Favourites.bat / To put them back: Restore-Favourites.bat
pause
