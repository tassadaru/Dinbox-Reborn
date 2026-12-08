@echo off
rem Dinbox Reborn (fix11+): puts saved favourites back on the TV. Usage: Restore-Favourites.bat [backup folder]
rem Pune inapoi pe televizor favoritele salvate. Fara parametru: cea mai noua copie din favourites-backup.
setlocal
cd /d "%~dp0"
set "ADB=platform-tools\adb.exe"
if not exist "%ADB%" set "ADB=..\platform-tools\adb.exe"
if not exist "%ADB%" (
  echo adb nu a fost gasit / adb not found.
  pause & exit /b 1
)
set "DIR=%~1"
if "%DIR%"=="" for /f "delims=" %%d in ('dir /b /ad /o-n favourites-backup 2^>nul') do if not defined DIR set "DIR=favourites-backup\%%d"
if "%DIR%"=="" (echo Nu exista nicio copie / No backup found in favourites-backup. & pause & exit /b 1)
if not exist "%DIR%\store.json" (echo Lipseste / Missing: %DIR%\store.json & pause & exit /b 1)
set "IP="
if exist device-ip.txt set /p IP=<device-ip.txt
if "%IP%"=="" set /p IP=Adresa IP a televizorului / TV IP address: 
"%ADB%" connect %IP%:5555 >nul
"%ADB%" -s %IP%:5555 get-state >nul 2>&1 || (echo Nu ma pot conecta / Can't connect to %IP%. & pause & exit /b 1)
echo Pun inapoi / Restoring: %DIR%
echo Favoritele actuale de pe televizor vor fi inlocuite / The TV's current favourites will be replaced.
set /p OK=Continui? / Continue? (y/N) 
if /i not "%OK%"=="y" (echo Anulat, nimic nu s-a schimbat / Cancelled, nothing changed. & pause & exit /b 0)
"%ADB%" -s %IP%:5555 shell am force-stop tv.dinboxtv.stb
"%ADB%" -s %IP%:5555 shell content write --uri content://tv.dinboxtv.stb.dinboxfix/store < "%DIR%\store.json" || (echo Esuat / Failed. Dinbox Reborn fix11+ instalat? / installed? & pause & exit /b 1)
if exist "%DIR%\thumbs.bin" "%ADB%" -s %IP%:5555 shell content write --uri content://tv.dinboxtv.stb.dinboxfix/thumbs < "%DIR%\thumbs.bin"
"%ADB%" -s %IP%:5555 shell am force-stop tv.dinboxtv.stb
echo.
echo Gata / Done. Deschide Dinbox: favoritele sunt inapoi / Open Dinbox: the favourites are back.
pause
