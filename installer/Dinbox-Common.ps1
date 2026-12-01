# Shared helpers for Install-Dinbox.ps1 and Restore-Original-Dinbox.ps1
$ErrorActionPreference = 'Continue'
$Here    = $PSScriptRoot
$Pkg     = 'tv.dinboxtv.stb'
$Launch  = 'tv.dinboxtv.stb/ru.dienet.wolfy.tv.androidstb.view.SplashActivity'
function Find-Apk([string]$name) { foreach ($d in @($Here, (Join-Path $Here '..\releases'))) { $p = Join-Path $d $name; if (Test-Path $p) { return (Resolve-Path $p).Path } }; return (Join-Path $Here $name) }
$Patched = Find-Apk 'Dinbox-2.6.1-fix2.apk'
$Original= Find-Apk 'Dinbox-2.6.1-original.apk'   # not in the repository: put the original APK next to this script
$Adb     = Join-Path $Here 'platform-tools\adb.exe'
if (-not (Test-Path $Adb)) { $c = Get-Command adb.exe -ErrorAction SilentlyContinue; if ($c) { $Adb = $c.Source } }
New-Item -ItemType Directory -Force (Join-Path $Here 'logs') | Out-Null
$script:Log = $null

function Log([string]$t, [string]$color = 'Gray') {
    $l = "{0}  {1}" -f (Get-Date -Format 'yyyy-MM-dd HH:mm:ss'), $t
    if ($script:Log) { Add-Content -Path $script:Log -Value $l }
    Write-Host $t -ForegroundColor $color
}
function A([string[]]$a) { ((& $Adb @a 2>&1 | ForEach-Object { "$_" }) -join "`n").Trim() }
function Sh([string]$serial, [string]$c) { A @('-s', $serial, 'shell', $c) }

function Connect-Device([string]$label) {
    if (-not (Test-Path $Adb)) { Write-Host 'adb.exe not found (platform-tools folder missing).' -ForegroundColor Red; return $null }
    $ip = Read-Host 'Fire TV / Fire Stick IP address (Settings > My Fire TV > About > Network)'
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
        Log 'Could not connect. Check: Settings > My Fire TV > Developer options > ADB debugging = ON, the TV prompt was accepted, same network.' Red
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
