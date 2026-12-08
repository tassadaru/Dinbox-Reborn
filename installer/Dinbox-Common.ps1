# Shared helpers for Install-Dinbox.ps1 and Restore-Original-Dinbox.ps1
$ErrorActionPreference = 'Continue'
$Here    = $PSScriptRoot
$Pkg     = 'tv.dinboxtv.stb'
$Launch  = 'tv.dinboxtv.stb/ru.dienet.wolfy.tv.androidstb.view.SplashActivity'
function Find-Apk([string]$name) { foreach ($d in @($Here, (Join-Path $Here '..\releases'))) { $p = Join-Path $d $name; if (Test-Path $p) { return (Resolve-Path $p).Path } }; return (Join-Path $Here $name) }
$Patched = Find-Apk 'Dinbox-2.6.1-fix11-beta.apk'
if (-not (Test-Path $Patched)) { $Patched = Find-Apk 'Dinbox-2.6.1-fix2.apk' }
$Original= Find-Apk 'Dinbox-2.6.1-original.apk'   # not in the repository: put the original APK next to this script
$Adb     = Join-Path $Here 'platform-tools\adb.exe'
if (-not (Test-Path $Adb)) { $c = Get-Command adb.exe -ErrorAction SilentlyContinue; if ($c) { $Adb = $c.Source } }
New-Item -ItemType Directory -Force (Join-Path $Here 'logs') | Out-Null

# adb (Android Debug Bridge) is needed to talk to the TV. Most PCs don't have it, so if it isn't
# next to these scripts or on the PATH, offer to download Google's official platform-tools.
$AdbUrl = 'https://dl.google.com/android/repository/platform-tools-latest-windows.zip'
function Get-Adb {
    if (Test-Path $script:Adb) { return $true }
    Write-Host ''
    Write-Host 'adb (the tool that talks to the TV) is not on this PC yet.' -ForegroundColor Yellow
    Write-Host "It can be downloaded now from Google (about 8 MB): $AdbUrl" -ForegroundColor Yellow
    $a = Read-Host 'Download it now? (Y/n)'
    if ($a -match '^[nN]') { Write-Host "Download it yourself and unzip it here, so that this file exists:`n  $script:Adb" -ForegroundColor Yellow; return $false }
    $zip = Join-Path $env:TEMP ('platform-tools-{0}.zip' -f (Get-Random))
    try {
        [Net.ServicePointManager]::SecurityProtocol = [Net.ServicePointManager]::SecurityProtocol -bor [Net.SecurityProtocolType]::Tls12
        Write-Host 'Downloading ...' -ForegroundColor Cyan
        $ProgressPreference = 'SilentlyContinue'    # the progress bar makes Invoke-WebRequest very slow on PowerShell 5
        Invoke-WebRequest -Uri $AdbUrl -OutFile $zip -UseBasicParsing
        Write-Host 'Unpacking ...' -ForegroundColor Cyan
        if (Get-Command Expand-Archive -ErrorAction SilentlyContinue) { Expand-Archive -Path $zip -DestinationPath $Here -Force }
        else { Add-Type -AssemblyName System.IO.Compression.FileSystem; [IO.Compression.ZipFile]::ExtractToDirectory($zip, $Here) }
    } catch {
        Write-Host "Download failed: $($_.Exception.Message)" -ForegroundColor Red
        Write-Host "Download it in a browser from $AdbUrl and unzip it here, so that this file exists:`n  $script:Adb" -ForegroundColor Yellow
        return $false
    } finally { Remove-Item $zip -ErrorAction SilentlyContinue }
    if (-not (Test-Path $script:Adb)) { Write-Host "adb.exe not found after unpacking: $script:Adb" -ForegroundColor Red; return $false }
    # Only use it if it really is Google's signed adb.exe
    $sig = Get-AuthenticodeSignature $script:Adb
    if ($sig.Status -ne 'Valid' -or $sig.SignerCertificate.Subject -notmatch 'O=Google LLC') {
        Write-Host "adb.exe is not validly signed by Google (status: $($sig.Status)). Not using it." -ForegroundColor Red
        Remove-Item (Join-Path $Here 'platform-tools') -Recurse -Force -ErrorAction SilentlyContinue
        return $false
    }
    Write-Host "adb ready: $script:Adb (signed by Google)" -ForegroundColor Green
    return $true
}
$script:Log = $null

function Log([string]$t, [string]$color = 'Gray') {
    $l = "{0}  {1}" -f (Get-Date -Format 'yyyy-MM-dd HH:mm:ss'), $t
    if ($script:Log) { Add-Content -Path $script:Log -Value $l }
    Write-Host $t -ForegroundColor $color
}
function A([string[]]$a) { ((& $Adb @a 2>&1 | ForEach-Object { "$_" }) -join "`n").Trim() }
function Sh([string]$serial, [string]$c) { A @('-s', $serial, 'shell', $c) }

function Connect-Device([string]$label) {
    if (-not (Get-Adb)) { return $null }
    Write-Host 'Where to find the IP address on the TV:' -ForegroundColor DarkGray
    Write-Host '  Fire TV:                         Settings > My Fire TV > About > Network' -ForegroundColor DarkGray
    Write-Host '  Google TV / Android TV / Shield: Settings > Network & Internet > your network' -ForegroundColor DarkGray
    $ip = Read-Host 'TV / stick IP address (for example 192.168.1.23)'
    $ip = $ip.Trim(); if ($ip -notmatch '^[\d.]+(:\d+)?$') { Write-Host 'Not an IP address.' -ForegroundColor Red; return $null }
    $serial = if ($ip -match ':') { $ip } else { "${ip}:5555" }
    $script:Log = Join-Path $Here ("logs\{0}_{1}_{2}.txt" -f (Get-Date -Format 'yyyyMMdd-HHmmss'), ($serial -replace '[:.]','-'), $label)
    Log "Connecting to $serial ... (accept the 'Allow USB debugging' prompt on the TV if it appears)" Cyan
    A @('connect', $serial) | Out-Null
    for ($i = 0; $i -lt 15; $i++) {
        if ((A @('-s', $serial, 'get-state')) -eq 'device') { break }
        Start-Sleep -Seconds 2; if ($i -eq 5) { A @('connect', $serial) | Out-Null }
    }
    if ((A @('-s', $serial, 'get-state')) -ne 'device') {
        Log 'Could not connect. Check: debugging is ON on the TV (Fire TV: Settings > My Fire TV > Developer options > ADB debugging; Google TV / Android TV: Settings > System > Developer options > USB debugging; Shield: Network debugging), the prompt on the TV was accepted, and the PC and TV are on the same network.' Red
        return $null
    }
    $model = Sh $serial 'getprop ro.product.model'
    $sdk   = Sh $serial 'getprop ro.build.version.sdk'
    $rel   = Sh $serial 'getprop ro.build.version.release'
    $fos   = Sh $serial 'getprop ro.build.version.name'
    $abi   = Sh $serial 'getprop ro.product.cpu.abi'
    Log "Device: $model | $fos | Android $rel (API $sdk) | CPU $abi" Green
    if ([int]$sdk -lt 17) { Log 'This device is older than Android 4.2 (API 17). Dinbox does not support it.' Red; return $null }
    return [pscustomobject]@{ Serial = $serial; Sdk = [int]$sdk; Model = $model }
}

function Get-InstalledVersion([string]$serial) {
    $d = Sh $serial "dumpsys package $Pkg"
    $m = [regex]::Match($d, 'versionName=(\S+)')
    if ($m.Success) { return $m.Groups[1].Value } else { return $null }
}

function Install-Apk([string]$serial, [string]$apk) {
    Log "Installing $(Split-Path $apk -Leaf) (85 MB, takes 1-3 minutes) ..." Cyan
    $o = A @('-s', $serial, 'install', '-r', $apk)
    Log $o
    return $o
}
