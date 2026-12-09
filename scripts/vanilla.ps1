#Requires -Version 5.1
<#
.SYNOPSIS
    vanillaOS for Windows - Install, harden, ad-block, and manage vanillaOS on Amazon Fire TV / Fire Stick.
.EXAMPLE
    .\scripts\vanilla.ps1 connect 192.168.1.50
    .\scripts\vanilla.ps1 all
    .\scripts\vanilla.ps1 adblock mullvad
    .\scripts\vanilla.ps1 restore
#>
param(
    [Parameter(Position = 0)]
    [string]$Command = "help",
    [Parameter(Position = 1)]
    [string]$Arg = ""
)

$ErrorActionPreference = "Continue"

$Root = (Resolve-Path (Join-Path $PSScriptRoot "..")).Path
$StateDir = Join-Path $Root "state"
$ToolsDir = Join-Path $Root "tools"
$AdbLocal = Join-Path $ToolsDir "platform-tools\adb.exe"
$ApkPath = Join-Path $Root "dist\vanillaOS.apk"
$TargetFile = Join-Path $StateDir "target"
$PkFile = Join-Path $StateDir "pk.txt"
$ChangesFile = Join-Path $StateDir "changes.txt"

$Pkg = "com.joshclark.vanillaos"
$Svc = "$Pkg/$Pkg.HomeService"

$OtaPackages = @(
    "com.amazon.device.software.ota",
    "com.amazon.device.software.ota.override",
    "com.amazon.tv.forcedotaupdater.v2"
)

$PrivPackages = @(
    "com.amazon.vizzini",
    "com.amazon.alexa.externalmediaplayer.fireos",
    "com.amazon.tv.alexanotifications",
    "com.amazon.hedwig",
    "com.amazon.tcomm",
    "com.amazon.client.metrics",
    "com.amazon.client.metrics.api",
    "com.amazon.device.crashmanager",
    "com.amazon.dp.logger",
    "com.amazon.logan",
    "com.amazon.wirelessmetrics.service",
    "com.amazon.kso",
    "com.amazon.precog"
)

New-Item -ItemType Directory -Force -Path $StateDir | Out-Null

function Get-AdbPath {
    if (Test-Path $AdbLocal) { return $AdbLocal }
    $cmd = Get-Command adb -ErrorAction SilentlyContinue
    if ($cmd) { return $cmd.Source }
    $candidates = @(
        (Join-Path $env:LOCALAPPDATA "Android\Sdk\platform-tools\adb.exe"),
        (Join-Path $env:USERPROFILE "AppData\Local\Android\Sdk\platform-tools\adb.exe")
    )
    if ($env:ANDROID_HOME) { $candidates += (Join-Path $env:ANDROID_HOME "platform-tools\adb.exe") }
    if ($env:ANDROID_SDK_ROOT) { $candidates += (Join-Path $env:ANDROID_SDK_ROOT "platform-tools\adb.exe") }
    foreach ($c in $candidates) {
        if ($c -and (Test-Path $c)) { return $c }
    }
    return $null
}

function Install-Adb {
    Write-Host "Downloading official Android Platform Tools (ADB) for Windows..." -ForegroundColor Cyan
    New-Item -ItemType Directory -Force -Path $ToolsDir | Out-Null
    $zipPath = Join-Path $ToolsDir "platform-tools.zip"
    $url = "https://dl.google.com/android/repository/platform-tools-latest-windows.zip"
    try {
        [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
        Invoke-WebRequest -Uri $url -OutFile $zipPath -UseBasicParsing
        Write-Host "Extracting to $ToolsDir..." -ForegroundColor Cyan
        Expand-Archive -Path $zipPath -DestinationPath $ToolsDir -Force
        Remove-Item $zipPath -Force -ErrorAction SilentlyContinue
        if (Test-Path $AdbLocal) {
            Write-Host "ADB ready: $AdbLocal" -ForegroundColor Green
            return $AdbLocal
        }
    } catch {
        Write-Host "Failed to download ADB automatically: $_" -ForegroundColor Red
        Write-Host "Install manually via: winget install Google.PlatformTools" -ForegroundColor Yellow
    }
    return $null
}

function Require-Adb {
    $adb = Get-AdbPath
    if (-not $adb) {
        Write-Host "ADB (Android Platform Tools) was not found on this PC." -ForegroundColor Yellow
        $adb = Install-Adb
        if (-not $adb) { exit 1 }
    }
    return $adb
}

function Get-Target {
    if (-not (Test-Path $TargetFile)) {
        Write-Host "No Fire TV connected yet. Run: .\scripts\vanilla.ps1 connect <TV-IP>" -ForegroundColor Red
        exit 1
    }
    return (Get-Content $TargetFile -Raw).Trim()
}

function Invoke-Adb {
    param([Parameter(ValueFromRemainingArguments = $true)][string[]]$ArgsList)
    $adb = Require-Adb
    $dev = Get-Target
    & $adb -s $dev @ArgsList
}

function Invoke-AdbShell {
    param([Parameter(ValueFromRemainingArguments = $true)][string[]]$ArgsList)
    $adb = Require-Adb
    $dev = Get-Target
    $out = & $adb -s $dev shell @ArgsList 2>&1
    return (($out | Out-String) -replace "`r", "").Trim()
}

function Find-FireTV {
    Write-Host "Scanning local network for Fire TV devices on port 5555..." -ForegroundColor Cyan
    $subnets = @()
    try {
        $ips = Get-NetIPAddress -AddressFamily IPv4 -ErrorAction Stop |
            Where-Object {
                $_.IPAddress -notlike "127.*" -and
                $_.IPAddress -notlike "169.254.*" -and
                $_.InterfaceAlias -notlike "*Loopback*" -and
                $_.InterfaceAlias -notlike "*vEthernet*" -and
                $_.InterfaceAlias -notlike "*WSL*"
            } | Select-Object -ExpandProperty IPAddress -Unique
        foreach ($ip in $ips) {
            $parts = $ip.Split('.')
            if ($parts.Length -eq 4) { $subnets += "$($parts[0]).$($parts[1]).$($parts[2])" }
        }
    } catch {
        $ipconfig = ipconfig | Select-String "IPv4 Address"
        foreach ($line in $ipconfig) {
            if ($line -match "(\d+\.\d+\.\d+)\.\d+") { $subnets += $matches[1] }
        }
    }
    $subnets = $subnets | Select-Object -Unique
    if (-not $subnets) {
        Write-Host "Could not determine local subnet. Pass your TV IP manually." -ForegroundColor Yellow
        return @()
    }

    $found = @()
    foreach ($net in $subnets) {
        $probes = @()
        for ($i = 1; $i -le 254; $i++) {
            $addr = "$net.$i"
            try {
                $tcp = New-Object System.Net.Sockets.TcpClient
                $iar = $tcp.BeginConnect($addr, 5555, $null, $null)
                $probes += [PSCustomObject]@{ Ip = $addr; Client = $tcp; Handle = $iar }
            } catch {}
        }
        Start-Sleep -Milliseconds 450
        foreach ($p in $probes) {
            try {
                if ($p.Handle.IsCompleted -and $p.Client.Connected) {
                    $found += $p.Ip
                }
            } catch {}
            finally {
                try { $p.Client.Close() } catch {}
            }
        }
    }
    return ($found | Select-Object -Unique)
}

function Connect-TV {
    param([string]$Ip)
    $adb = Require-Adb
    if (-not $Ip) {
        $found = @(Find-FireTV)
        if ($found.Count -eq 0) {
            Write-Host "No Fire TV with ADB on port 5555 found on your network." -ForegroundColor Red
            Write-Host "Check Settings -> My Fire TV -> Developer Options -> ADB Debugging (ON), then pass the IP:" -ForegroundColor Yellow
            Write-Host "  .\scripts\vanilla.ps1 connect 192.168.1.50" -ForegroundColor Yellow
            exit 1
        }
        $Ip = $found[0]
        Write-Host "Found Fire TV at $Ip" -ForegroundColor Green
    }
    $Ip = $Ip.Trim() -replace ":5555$", ""
    $target = "${Ip}:5555"
    Set-Content -Path $TargetFile -Value $target -NoNewline

    & $adb connect $target
    Start-Sleep -Seconds 2
    $state = (& $adb -s $target get-state 2>&1 | Out-String).Trim()
    if ($state -eq "device") {
        Write-Host "Connected and authorized: $target" -ForegroundColor Green
        return $true
    } elseif ($state -match "unauthorized") {
        Write-Host ""
        Write-Host "ACTION REQUIRED ON YOUR TV:" -ForegroundColor Yellow
        Write-Host "  Look at your Fire TV screen for 'Allow USB debugging?'" -ForegroundColor White
        Write-Host "  Check 'Always allow from this computer' and press OK." -ForegroundColor White
        Write-Host ""
        Read-Host "Press Enter after approving on your TV"
        & $adb connect $target | Out-Null
        Start-Sleep -Seconds 1
        $state2 = (& $adb -s $target get-state 2>&1 | Out-String).Trim()
        if ($state2 -eq "device") {
            Write-Host "Connected and authorized: $target" -ForegroundColor Green
            return $true
        }
        Write-Host "Still not authorized ($state2). Re-run connect after approving." -ForegroundColor Red
        return $false
    } else {
        Write-Host "Connection state: $state" -ForegroundColor Red
        return $false
    }
}

function Enable-HomeService {
    $cur = Invoke-AdbShell "settings get secure enabled_accessibility_services"
    if ($cur -like "*$Svc*") {
        $new = $cur
    } elseif ([string]::IsNullOrWhiteSpace($cur) -or $cur -eq "null") {
        $new = $Svc
    } else {
        $new = "${cur}:${Svc}"
    }
    Invoke-AdbShell "settings put secure enabled_accessibility_services $new" | Out-Null
    Invoke-AdbShell "settings put secure accessibility_enabled 1" | Out-Null
}

function Invoke-Install {
    if (-not (Test-Path $ApkPath)) {
        Write-Host "dist\vanillaOS.apk not found; building from source..." -ForegroundColor Yellow
        & (Join-Path $PSScriptRoot "build.ps1")
        if ($LASTEXITCODE -ne 0) { exit 1 }
    }
    Write-Host "Installing vanillaOS APK..." -ForegroundColor Cyan
    Invoke-Adb install -r $ApkPath
    if ($LASTEXITCODE -ne 0) {
        Write-Host "APK install failed." -ForegroundColor Red
        exit 1
    }

    Write-Host "Granting permissions and enabling Home takeover..." -ForegroundColor Cyan
    $grants = @(
        "pm grant $Pkg android.permission.WRITE_SECURE_SETTINGS",
        "appops set $Pkg SYSTEM_ALERT_WINDOW allow",
        "appops set $Pkg GET_USAGE_STATS allow",
        "appops set $Pkg WRITE_SETTINGS allow",
        "pm grant $Pkg android.permission.RECORD_AUDIO",
        "pm grant $Pkg android.permission.READ_EXTERNAL_STORAGE",
        "pm grant $Pkg android.permission.READ_LOGS",
        "am force-stop $Pkg",
        "pm grant $Pkg android.permission.ACCESS_FINE_LOCATION",
        "pm grant $Pkg android.permission.ACCESS_COARSE_LOCATION"
    )
    foreach ($g in $grants) {
        Invoke-AdbShell $g | Out-Null
    }
    Enable-HomeService
    Invoke-AdbShell "am start -n $Pkg/.MainActivity" | Out-Null
    Start-Sleep -Seconds 2

    $modelDir = Join-Path $Root "vendor\model\vosk-model-small-en-us-0.15"
    $dest = "/sdcard/vanillaOS/vosk-model"
    if (Test-Path $modelDir) {
        $check = Invoke-AdbShell "ls $dest/am/final.mdl"
        if ($check -notmatch "final\.mdl" -or $check -match "No such file") {
            Write-Host "Pushing offline voice model (this takes ~10-20 seconds)..." -ForegroundColor Cyan
            Invoke-AdbShell "mkdir -p $dest" | Out-Null
            foreach ($item in (Get-ChildItem -Path $modelDir)) {
                Invoke-Adb push $item.FullName "$dest/" | Out-Null
            }
            Write-Host "On-device voice model installed." -ForegroundColor Green
        } else {
            Write-Host "On-device voice model already present." -ForegroundColor DarkGray
        }
    }
    Write-Host "vanillaOS installed, Home takeover enabled." -ForegroundColor Green
}

function Disable-Package {
    param([string]$PackageName, [string[]]$InstalledList)
    if ($InstalledList -notcontains "package:$PackageName") {
        Write-Host "  -    $PackageName (not on this device)" -ForegroundColor DarkGray
        return
    }
    $out = Invoke-AdbShell "pm disable-user --user 0 $PackageName"
    if ($out -match "disabled") {
        Write-Host "  OFF  $PackageName" -ForegroundColor Green
        Add-Content -Path $ChangesFile -Value "disable $PackageName"
        return
    }
    $out2 = Invoke-AdbShell "pm uninstall -k --user 0 $PackageName"
    if ($out2 -match "Success") {
        Write-Host "  OFF  $PackageName (removed for user, restorable)" -ForegroundColor Green
        Add-Content -Path $ChangesFile -Value "uninstall $PackageName"
    } else {
        Write-Host "  FAIL $PackageName : $out" -ForegroundColor Yellow
    }
}

function Invoke-Harden {
    $pkgRaw = Invoke-AdbShell "pm list packages"
    $installed = $pkgRaw -split "`n" | ForEach-Object { $_.Trim() } | Where-Object { $_ }
    Set-Content -Path $PkFile -Value ($installed -join "`n")

    Write-Host "Updates:" -ForegroundColor Cyan
    foreach ($p in $OtaPackages) { Disable-Package -PackageName $p -InstalledList $installed }

    Write-Host "Alexa / telemetry / ads:" -ForegroundColor Cyan
    foreach ($p in $PrivPackages) { Disable-Package -PackageName $p -InstalledList $installed }

    Invoke-AdbShell "settings put secure limit_ad_tracking 1" | Out-Null
    Write-Host "Interest-based ad tracking: limited" -ForegroundColor Green
}

function Set-AdBlock {
    param([string]$Provider = "adguard")
    if (-not $Provider) { $Provider = "adguard" }
    switch ($Provider.ToLower()) {
        "off" {
            Invoke-AdbShell "settings put global private_dns_mode off" | Out-Null
            Write-Host "Ad blocker off." -ForegroundColor Yellow
            return
        }
        "adguard"  { $hostName = "dns.adguard-dns.com" }
        "mullvad"  { $hostName = "adblock.dns.mullvad.net" }
        "controld" { $hostName = "x-oisd.freedns.controld.com" }
        "oisd"     { $hostName = "x-oisd.freedns.controld.com" }
        default   { $hostName = $Provider }
    }
    Invoke-AdbShell "settings put global private_dns_specifier $hostName" | Out-Null
    Invoke-AdbShell "settings put global private_dns_mode hostname" | Out-Null
    Write-Host "System-wide ad blocking enabled via $hostName" -ForegroundColor Green
}

function Show-Status {
    $dev = Get-Target
    $model = Invoke-AdbShell "getprop ro.product.model"
    $ver = Invoke-AdbShell "getprop ro.build.version.name"
    $a11y = Invoke-AdbShell "settings get secure enabled_accessibility_services"
    $dnsMode = Invoke-AdbShell "settings get global private_dns_mode"
    $dnsSpec = Invoke-AdbShell "settings get global private_dns_specifier"
    Write-Host "device:  $dev ($model / Fire OS $ver)"
    Write-Host "service: $a11y"
    Write-Host "dns:     $dnsMode $dnsSpec"
    $disabled = (Invoke-AdbShell "pm list packages -d") -split "`n" | ForEach-Object { $_.Trim() }
    foreach ($p in ($OtaPackages + $PrivPackages)) {
        if ($disabled -contains "package:$p") {
            Write-Host "  disabled $p" -ForegroundColor DarkGray
        }
    }
}

function Invoke-Restore {
    if (Test-Path $ChangesFile) {
        $lines = Get-Content $ChangesFile | Sort-Object -Unique
        foreach ($line in $lines) {
            $parts = $line.Trim() -split "\s+"
            if ($parts.Length -ge 2) {
                $mode = $parts[0]
                $p = $parts[1]
                if ($mode -eq "disable") {
                    Invoke-AdbShell "pm enable $p" | Out-Null
                } else {
                    Invoke-AdbShell "cmd package install-existing $p" | Out-Null
                }
                Write-Host "  ON   $p" -ForegroundColor Cyan
            }
        }
        $ts = [int][double]::Parse((Get-Date -UFormat %s))
        Move-Item -Path $ChangesFile -Destination (Join-Path $StateDir "changes.restored.$ts") -Force
    }
    Set-AdBlock -Provider "off"
    $cur = Invoke-AdbShell "settings get secure enabled_accessibility_services"
    if ($cur -and $cur -ne "null") {
        $parts = $cur -split ":" | Where-Object { $_ -and $_ -ne $Svc }
        $updated = $parts -join ":"
        if ($updated) {
            Invoke-AdbShell "settings put secure enabled_accessibility_services $updated" | Out-Null
        } else {
            Invoke-AdbShell "settings delete secure enabled_accessibility_services" | Out-Null
        }
    }
    Write-Host "Restored to stock Fire TV settings." -ForegroundColor Green
    Write-Host "To also remove the app, run: adb uninstall $Pkg" -ForegroundColor DarkGray
}

function Save-Screenshot {
    param([string]$OutPath)
    if (-not $OutPath) { $OutPath = Join-Path $StateDir "screen.png" }
    $adb = Require-Adb
    $dev = Get-Target
    cmd /c "`"$adb`" -s $dev exec-out screencap -p > `"$OutPath`""
    if (Test-Path $OutPath) {
        Write-Host "Saved $OutPath" -ForegroundColor Green
    }
}

function Start-InteractiveMenu {
    Clear-Host
    Write-Host "==================================================" -ForegroundColor White
    Write-Host "   vanillaOS for Amazon Fire TV (Windows Setup)   " -ForegroundColor White
    Write-Host "==================================================" -ForegroundColor White
    Write-Host ""

    Require-Adb | Out-Null

    $savedTarget = if (Test-Path $TargetFile) { (Get-Content $TargetFile -Raw).Trim() } else { "" }
    Write-Host "Step 1: Connect to your Fire TV / Fire Stick" -ForegroundColor Cyan
    Write-Host "  (Make sure ADB Debugging is ON in Settings -> My Fire TV -> Developer Options)" -ForegroundColor DarkGray
    if ($savedTarget) {
        $ipPrompt = Read-Host "Enter Fire TV IP [Enter to reuse $savedTarget, or 'scan' to auto-find]"
        if (-not $ipPrompt) { $ipToUse = $savedTarget }
        elseif ($ipPrompt.ToLower() -eq "scan") { $ipToUse = "" }
        else { $ipToUse = $ipPrompt }
    } else {
        $ipToUse = Read-Host "Enter Fire TV IP (e.g. 192.168.1.50), or press Enter to auto-scan"
    }

    $ok = Connect-TV -Ip $ipToUse
    if (-not $ok) {
        Write-Host "Could not connect to Fire TV. Exiting." -ForegroundColor Red
        return
    }

    Write-Host ""
    Write-Host "Step 2: Choose what to do" -ForegroundColor Cyan
    Write-Host "  [1] Full Install (vanillaOS + Offline Voice + Harden + AdGuard Ad Blocker) [Recommended]"
    Write-Host "  [2] Install Launcher + Offline Voice only (keep stock updates & Alexa)"
    Write-Host "  [3] Change Ad Blocker (AdGuard / Mullvad / Off)"
    Write-Host "  [4] Show Device Status"
    Write-Host "  [5] Restore Fire TV to Stock & Uninstall vanillaOS"
    Write-Host "  [Q] Quit"
    Write-Host ""
    $choice = Read-Host "Select an option"

    switch ($choice.ToUpper()) {
        "1" {
            Invoke-Install
            Invoke-Harden
            Set-AdBlock -Provider "adguard"
            Write-Host ""
            Write-Host "All done! Press the Home button on your Fire TV remote." -ForegroundColor Green
        }
        "2" {
            Invoke-Install
            Write-Host ""
            Write-Host "All done! Press the Home button on your Fire TV remote." -ForegroundColor Green
        }
        "3" {
            $prov = Read-Host "Enter provider (adguard / mullvad / controld / off / custom DoT hostname)"
            Set-AdBlock -Provider $prov
        }
        "4" { Show-Status }
        "5" {
            Invoke-Restore
            $rm = Read-Host "Also uninstall the vanillaOS app? (Y/n)"
            if ($rm.ToUpper() -ne "N") {
                Invoke-Adb uninstall $Pkg
            }
        }
        default { Write-Host "Bye." }
    }
}

switch ($Command.ToLower()) {
    "setup-adb" { Install-Adb | Out-Null }
    "find"      { Find-FireTV }
    "connect"   { Connect-TV -Ip $Arg | Out-Null }
    "install"   { Invoke-Install }
    "harden"    { Invoke-Harden }
    "adblock"   { Set-AdBlock -Provider $Arg }
    "all"       { Invoke-Install; Invoke-Harden; Set-AdBlock -Provider "adguard" }
    "status"    { Show-Status }
    "restore"   { Invoke-Restore }
    "shot"      { Save-Screenshot -OutPath $Arg }
    "menu"      { Start-InteractiveMenu }
    default {
        Write-Host "vanillaOS Windows CLI:" -ForegroundColor White
        Write-Host "  .\scripts\vanilla.ps1 menu                           Interactive setup wizard"
        Write-Host "  .\scripts\vanilla.ps1 setup-adb                      Download official Windows ADB tools"
        Write-Host "  .\scripts\vanilla.ps1 find                           Scan local network for Fire TVs on :5555"
        Write-Host "  .\scripts\vanilla.ps1 connect [ip]                   Connect to Fire TV (auto-scans if IP omitted)"
        Write-Host "  .\scripts\vanilla.ps1 all                            Install + harden + AdGuard DNS ad blocker"
        Write-Host "  .\scripts\vanilla.ps1 install                        Install APK, grant permissions, push voice model"
        Write-Host "  .\scripts\vanilla.ps1 harden                         Disable OTAs, Alexa & telemetry"
        Write-Host "  .\scripts\vanilla.ps1 adblock [adguard|mullvad|controld|off]  Configure Private DNS ad blocker"
        Write-Host "  .\scripts\vanilla.ps1 status                         Show connected Fire TV status"
        Write-Host "  .\scripts\vanilla.ps1 shot [path.png]                Capture TV screenshot"
        Write-Host "  .\scripts\vanilla.ps1 restore                        Undo all changes & release Home button"
    }
}
