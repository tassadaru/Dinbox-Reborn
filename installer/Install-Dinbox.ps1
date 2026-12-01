# Installs the ExoPlayer-fixed Dinbox 2.6.1 on any Fire TV / Fire Stick (Fire OS 3 to 8, Android 4.2+).
# Undo: Restore-Original-Dinbox.bat (puts the original Dinbox 2.6.1 back).
. (Join-Path $PSScriptRoot 'Dinbox-Common.ps1')
Write-Host "`n=== Dinbox 2.6.1 ExoPlayer fix - installer ===`n" -ForegroundColor Cyan
$d = Connect-Device 'install'; if (-not $d) { Read-Host 'Press Enter to close'; exit 1 }
$s = $d.Serial
if (-not (Test-Path $Patched)) { Log "Not found: $Patched" Red; Read-Host 'Press Enter to close'; exit 1 }
$ver = Get-InstalledVersion $s
if ($ver) { Log "Dinbox $ver is installed now." } else { Log 'Dinbox is not installed now.' }
Log 'UNDO: Restore-Original-Dinbox.bat (installs the original Dinbox 2.6.1; log in again).' Yellow

$o = Install-Apk $s $Patched
if ($o -match 'INSTALL_FAILED_UPDATE_INCOMPATIBLE|signatures do not match|INSTALL_FAILED_VERSION_DOWNGRADE') {
    Write-Host ''
    Write-Host 'The Dinbox on this TV is the original (different signature) or a newer version.' -ForegroundColor Yellow
    Write-Host 'To install the fixed build, the current Dinbox must be uninstalled first.' -ForegroundColor Yellow
    Write-Host 'Its settings and login are deleted: you will log in to Dinbox again afterwards.' -ForegroundColor Yellow
    if ($d.Sdk -le 28) { Write-Host '(Fire OS 6/7 alternative that keeps the login: the Fix-Dinbox settings method in FireStick\Dinbox-Preservation.)' -ForegroundColor DarkGray }
    $a = Read-Host 'Uninstall the current Dinbox and install the fixed one? (y/N)'
    if ($a -notmatch '^[yY]') { Log 'Cancelled. Nothing was changed.' Yellow; Read-Host 'Press Enter to close'; exit 0 }
    Log "Uninstalling current Dinbox ($ver). UNDO: Restore-Original-Dinbox.bat" Yellow
    Log (A @('-s', $s, 'uninstall', $Pkg))
    $o = Install-Apk $s $Patched
}
if ($o -notmatch 'Success') { Log 'Install failed - see the message above. Nothing else was changed.' Red; Read-Host 'Press Enter to close'; exit 1 }
Log "Installed: Dinbox $(Get-InstalledVersion $s) (ExoPlayer fix)." Green
Sh $s "am start -n $Launch" | Out-Null
Log 'Dinbox started on the TV. Log in (if asked), answer the photos/media prompt with Deny, and start a live channel.' Cyan

$a = Read-Host "`nWhen a live channel is playing, press Enter to check the player (or type s to skip)"
if ($a -ne 's') {
    $n = ((Sh $s 'dumpsys media.player') -split "`n" | Where-Object { $_ -match 'connId' }).Count
    $ms = [regex]::Match((Sh $s 'dumpsys meminfo mediaserver'), 'TOTAL:?\s+(\d+)').Groups[1].Value
    if ($n -eq 0) { Log "OK: Dinbox is using ExoPlayer (0 native MediaPlayer sessions; mediaserver $ms kB)." Green }
    else { Log "WARNING: $n native MediaPlayer session(s) - Dinbox may be using the native player. In Dinbox: Settings > Player > ExoPlayer." Red }
}
Log "Log saved: $script:Log"
Read-Host 'Done. Press Enter to close'
