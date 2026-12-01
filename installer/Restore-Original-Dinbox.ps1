# Undo for Install-Dinbox: removes the fixed build and installs the original Dinbox 2.6.1 (log in again afterwards).
. (Join-Path $PSScriptRoot 'Dinbox-Common.ps1')
Write-Host "`n=== Restore the original Dinbox 2.6.1 ===`n" -ForegroundColor Cyan
$d = Connect-Device 'restore'; if (-not $d) { Read-Host 'Press Enter to close'; exit 1 }
$s = $d.Serial
if (-not (Test-Path $Original)) { Log "Put the original Dinbox 2.6.1 APK next to this script as Dinbox-2.6.1-original.apk (not included in the repository)." Red; Read-Host 'Press Enter to close'; exit 1 }
$ver = Get-InstalledVersion $s
Write-Host 'This uninstalls the Dinbox on the TV (settings and login are deleted) and installs the original 2.6.1.' -ForegroundColor Yellow
$a = Read-Host 'Continue? (y/N)'
if ($a -notmatch '^[yY]') { Log 'Cancelled. Nothing was changed.' Yellow; Read-Host 'Press Enter to close'; exit 0 }
if ($ver) { Log "Uninstalling Dinbox $ver ..." Yellow; Log (A @('-s', $s, 'uninstall', $Pkg)) }
$o = Install-Apk $s $Original
if ($o -notmatch 'Success') { Log 'Install failed - see the message above.' Red; Read-Host 'Press Enter to close'; exit 1 }
Sh $s "am start -n $Launch" | Out-Null
Log 'Original Dinbox 2.6.1 installed and started. Log in again. (It uses the native player by default, which leaks memory on Fire TV.)' Green
Log "Log saved: $script:Log"
Read-Host 'Done. Press Enter to close'
