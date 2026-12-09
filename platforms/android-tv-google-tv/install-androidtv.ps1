#Requires -Version 5.1
<#
.SYNOPSIS
    vanillaOS installer for Google TV & Android TV on Windows.
.EXAMPLE
    .\install-androidtv.ps1 connect 192.168.1.120
    .\install-androidtv.ps1 install
    .\install-androidtv.ps1 adblock controld
#>
param(
    [Parameter(Position = 0)][string]$Command = "help",
    [Parameter(Position = 1)][string]$Arg = ""
)

$ErrorActionPreference = "Stop"
$Root = (Resolve-Path (Join-Path $PSScriptRoot "..\..")).Path
$State = Join-Path $Root "state"
New-Item -ItemType Directory -Force -Path $State | Out-Null
$Pkg = "com.joshclark.vanillaos"
$Svc = "$Pkg/$Pkg.HomeService"
$Apk = Join-Path $Root "dist\vanillaOS.apk"
$TargetFile = Join-Path $State "androidtv_target"
$Launchers = @("com.google.android.apps.tv.launcherx", "com.google.android.tungsten.setupwraith", "com.google.android.tvlauncher")

$Adb = (Get-Command adb -ErrorAction SilentlyContinue | Select-Object -ExpandProperty Source)
if (-not $Adb) { $Adb = Join-Path $env:LOCALAPPDATA "Android\Sdk\platform-tools\adb.exe" }
if (-not (Test-Path $Adb)) { Write-Host "ADB not found. Install Android Platform-Tools or run ..\..\install.bat first." -ForegroundColor Red; exit 1 }

function Invoke-Adb { param([string[]]$A)
    if (Test-Path $TargetFile) { $t = (Get-Content $TargetFile -Raw).Trim(); if ($t) { & $Adb -s $t @A; return } }
    & $Adb @A
}

switch ($Command.ToLower()) {
    "connect" {
        if (-not $Arg) { Write-Host "Usage: .\install-androidtv.ps1 connect <TV-IP>"; exit 1 }
        $ep = if ($Arg -match ":") { $Arg } else { "${Arg}:5555" }
        Set-Content -Path $TargetFile -Value $ep
        & $Adb connect $ep
        & $Adb -s $ep get-state
    }
    "install" {
        if (-not (Test-Path $Apk)) { throw "Missing $Apk. Run scripts\build.ps1 first." }
        Invoke-Adb @("install", "-r", $Apk)
        Invoke-Adb @("shell", "pm", "grant", $Pkg, "android.permission.WRITE_SECURE_SETTINGS")
        Invoke-Adb @("shell", "appops", "set", $Pkg, "SYSTEM_ALERT_WINDOW", "allow")
        Invoke-Adb @("shell", "appops", "set", $Pkg, "GET_USAGE_STATS", "allow")
        Invoke-Adb @("shell", "appops", "set", $Pkg, "WRITE_SETTINGS", "allow")
        Invoke-Adb @("shell", "pm", "grant", $Pkg, "android.permission.RECORD_AUDIO")
        $cur = (Invoke-Adb @("shell", "settings", "get", "secure", "enabled_accessibility_services") | Out-String).Trim()
        if ($cur -eq "" -or $cur -eq "null") { $new = $Svc } elseif ($cur -notlike "*$Svc*") { $new = "${cur}:$Svc" } else { $new = $cur }
        Invoke-Adb @("shell", "settings", "put", "secure", "enabled_accessibility_services", $new)
        Invoke-Adb @("shell", "settings", "put", "secure", "accessibility_enabled", "1")
        Invoke-Adb @("shell", "cmd", "package", "set-home-activity", "$Pkg/.MainActivity")
        Invoke-Adb @("shell", "am", "start", "-n", "$Pkg/.MainActivity")
        Write-Host "vanillaOS installed on Google TV / Android TV!" -ForegroundColor Green
    }
    "takeover" {
        foreach ($l in $Launchers) {
            $has = (Invoke-Adb @("shell", "pm", "list", "packages", $l) | Out-String)
            if ($has -match "package:$l") {
                Invoke-Adb @("shell", "pm", "disable-user", "--user", "0", $l)
                Add-Content (Join-Path $State "androidtv_disabled.txt") $l
                Write-Host "Disabled $l" -ForegroundColor Yellow
            }
        }
        Invoke-Adb @("shell", "cmd", "package", "set-home-activity", "$Pkg/.MainActivity")
        Invoke-Adb @("shell", "am", "start", "-n", "$Pkg/.MainActivity")
    }
    "adblock" {
        $p = if ($Arg) { $Arg.ToLower() } else { "controld" }
        if ($p -eq "off") { Invoke-Adb @("shell", "settings", "put", "global", "private_dns_mode", "off"); Write-Host "Private DNS off"; break }
        $h = switch ($p) { "adguard" { "dns.adguard-dns.com" } "mullvad" { "adblock.dns.mullvad.net" } "controld" { "x-oisd.freedns.controld.com" } "oisd" { "x-oisd.freedns.controld.com" } default { $p } }
        Invoke-Adb @("shell", "settings", "put", "global", "private_dns_specifier", $h)
        Invoke-Adb @("shell", "settings", "put", "global", "private_dns_mode", "hostname")
        Write-Host "Private DNS set to $h" -ForegroundColor Green
    }
    "restore" {
        $f = Join-Path $State "androidtv_disabled.txt"
        if (Test-Path $f) {
            Get-Content $f | Sort-Object -Unique | ForEach-Object { if ($_) { Invoke-Adb @("shell", "pm", "enable", $_) } }
            Remove-Item $f -Force
        }
        Invoke-Adb @("shell", "settings", "put", "global", "private_dns_mode", "off")
        Write-Host "Stock Google TV / Android TV restored." -ForegroundColor Green
    }
    default {
        Write-Host "Usage: .\install-androidtv.ps1 [connect <ip> | install | takeover | adblock [controld|adguard|mullvad|off] | restore]"
    }
}
