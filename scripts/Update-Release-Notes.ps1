# Puts the texts from docs\release-notes\fixN.md on the matching GitHub release pages
# (v2.6.1-fixN) of tassadaru/Dinbox-Reborn, and sets each release title.
# Uses the GitHub CLI (gh) with YOUR GitHub login. Nothing is changed until you answer y.
$ErrorActionPreference = 'Stop'
try { [Console]::OutputEncoding = [Text.Encoding]::UTF8; $OutputEncoding = [Text.Encoding]::UTF8 } catch { }
$Repo  = 'tassadaru/Dinbox-Reborn'
$Notes = Join-Path (Split-Path $PSScriptRoot -Parent) 'docs\release-notes'
Write-Host "`n=== Update the GitHub release texts of $Repo ===`n" -ForegroundColor Cyan

if (-not (Get-Command gh -ErrorAction SilentlyContinue)) {
    Write-Host 'The GitHub CLI (gh) is not installed.' -ForegroundColor Yellow
    Write-Host 'Install it with:  winget install --id GitHub.cli   (or from https://cli.github.com)'
    Write-Host 'Then close this window and run this script again.'
    Read-Host 'Press Enter to close'; exit 1
}
& gh auth status 2>$null | Out-Null
if ($LASTEXITCODE -ne 0) {
    Write-Host 'Log in to GitHub first (a browser window opens):' -ForegroundColor Yellow
    & gh auth login --hostname github.com --web
    if ($LASTEXITCODE -ne 0) { Read-Host 'Login failed. Press Enter to close'; exit 1 }
}

$files = Get-ChildItem $Notes -Filter 'fix*.md' | Sort-Object { [int]($_.BaseName -replace '\D','') }
if (-not $files) { Write-Host "No files in $Notes" -ForegroundColor Red; Read-Host 'Press Enter to close'; exit 1 }
$plan = foreach ($f in $files) {
    $tag   = "v2.6.1-$($f.BaseName)"
    # -Encoding UTF8: Windows PowerShell 5.1 otherwise reads the file as ANSI and garbles Romanian letters in the title
    $first = (Get-Content $f.FullName -Encoding UTF8 | Where-Object { $_ -match '^\*\*Dinbox Reborn' } | Select-Object -First 1)
    $title = if ($first -match '^\*\*(Dinbox Reborn [^*]+)\*\*') { $Matches[1] } else { "Dinbox Reborn 2.6.1-$($f.BaseName)" }
    [pscustomobject]@{ Tag = $tag; Title = $title; File = $f.FullName }
}
$plan | Format-Table Tag, Title -AutoSize
$a = Read-Host "Replace the text and title of these $($plan.Count) releases on GitHub? (y/N)"
if ($a -notmatch '^[yY]') { Write-Host 'Cancelled. Nothing was changed.' -ForegroundColor Yellow; Read-Host 'Press Enter to close'; exit 0 }

$failed = 0
foreach ($p in $plan) {
    & gh release edit $p.Tag --repo $Repo --title $p.Title --notes-file $p.File | Out-Null
    if ($LASTEXITCODE -eq 0) { Write-Host "OK      $($p.Tag)" -ForegroundColor Green }
    else { Write-Host "FAILED  $($p.Tag)" -ForegroundColor Red; $failed++ }
}
if ($failed -eq 0) { Write-Host "`nDone: https://github.com/$Repo/releases" -ForegroundColor Green }
Read-Host 'Press Enter to close'
