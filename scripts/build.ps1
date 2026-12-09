#Requires -Version 5.1
<#
.SYNOPSIS
    Builds dist\vanillaOS.apk on Windows using raw Android SDK tools (no Gradle).
#>
$ErrorActionPreference = "Stop"

$Root = (Resolve-Path (Join-Path $PSScriptRoot "..")).Path
$Sdk = if ($env:ANDROID_HOME) { $env:ANDROID_HOME }
       elseif ($env:ANDROID_SDK_ROOT) { $env:ANDROID_SDK_ROOT }
       else { Join-Path $env:LOCALAPPDATA "Android\Sdk" }

if (-not (Test-Path $Sdk)) {
    Write-Host "Android SDK not found at $Sdk. Set ANDROID_HOME or install Android SDK command-line tools." -ForegroundColor Red
    exit 1
}

$BuildTools = Get-ChildItem (Join-Path $Sdk "build-tools") -Directory | Sort-Object { [version]($_.Name -replace "-.*","") } | Select-Object -Last 1
if (-not $BuildTools) { throw "No Android build-tools found under $Sdk\build-tools" }
$Bt = $BuildTools.FullName

$AndroidJar = Join-Path $Sdk "platforms\android-34\android.jar"
if (-not (Test-Path $AndroidJar)) {
    $AndroidJar = (Get-ChildItem (Join-Path $Sdk "platforms\*\android.jar") | Sort-Object FullName | Select-Object -Last 1).FullName
}
if (-not $AndroidJar) { throw "No android.jar found under $Sdk\platforms" }

$OutDir = Join-Path $Root "build"
if (Test-Path $OutDir) { Remove-Item $OutDir -Recurse -Force }
New-Item -ItemType Directory -Force -Path (Join-Path $OutDir "gen"), (Join-Path $OutDir "cls"), (Join-Path $Root "dist"), (Join-Path $Root "keystore") | Out-Null

Write-Host "Compiling resources..." -ForegroundColor Cyan
& (Join-Path $Bt "aapt2.exe") compile --dir (Join-Path $Root "app\res") -o (Join-Path $OutDir "res.zip")
& (Join-Path $Bt "aapt2.exe") link -o (Join-Path $OutDir "base.apk") -I $AndroidJar `
    --manifest (Join-Path $Root "app\AndroidManifest.xml") (Join-Path $OutDir "res.zip") `
    --java (Join-Path $OutDir "gen") --min-sdk-version 25 --target-sdk-version 28

$VendorDir = Join-Path $Root "vendor"
$VendorJars = @(Get-ChildItem (Join-Path $VendorDir "libs\*.jar") -ErrorAction SilentlyContinue | Select-Object -ExpandProperty FullName)
$Classpath = (@($AndroidJar) + $VendorJars) -join ";"

$JavaFiles = @(
    Get-ChildItem (Join-Path $Root "app\src") -Recurse -Filter "*.java" | Select-Object -ExpandProperty FullName
    Get-ChildItem (Join-Path $OutDir "gen") -Recurse -Filter "*.java" | Select-Object -ExpandProperty FullName
)

Write-Host "Compiling Java sources..." -ForegroundColor Cyan
& javac -nowarn --release 8 -encoding UTF-8 -classpath $Classpath -d (Join-Path $OutDir "cls") @JavaFiles

Write-Host "Dexing with d8..." -ForegroundColor Cyan
$ClassFiles = @(Get-ChildItem (Join-Path $OutDir "cls") -Recurse -Filter "*.class" | Select-Object -ExpandProperty FullName)
& (Join-Path $Bt "d8.bat") --release --min-api 25 --lib $AndroidJar --output $OutDir @ClassFiles @VendorJars

Write-Host "Packaging APK..." -ForegroundColor Cyan
$UnsignedApk = Join-Path $OutDir "u.apk"
Copy-Item (Join-Path $OutDir "base.apk") $UnsignedApk -Force

Add-Type -AssemblyName System.IO.Compression
Add-Type -AssemblyName System.IO.Compression.FileSystem
$zip = [System.IO.Compression.ZipFile]::Open($UnsignedApk, [System.IO.Compression.ZipArchiveMode]::Update)
try {
    foreach ($dex in (Get-ChildItem $OutDir -Filter "classes*.dex")) {
        [System.IO.Compression.ZipFileExtensions]::CreateEntryFromFile($zip, $dex.FullName, $dex.Name, [System.IO.Compression.CompressionLevel]::Optimal) | Out-Null
    }
    $JniDir = Join-Path $VendorDir "jni"
    if (Test-Path $JniDir) {
        foreach ($so in (Get-ChildItem $JniDir -Recurse -File)) {
            $rel = "lib/" + ($so.FullName.Substring($JniDir.Length + 1) -replace "\\", "/")
            [System.IO.Compression.ZipFileExtensions]::CreateEntryFromFile($zip, $so.FullName, $rel, [System.IO.Compression.CompressionLevel]::NoCompression) | Out-Null
        }
    }
} finally {
    $zip.Dispose()
}

$AlignedApk = Join-Path $OutDir "a.apk"
& (Join-Path $Bt "zipalign.exe") -f -p 4 $UnsignedApk $AlignedApk

$Keystore = Join-Path $Root "keystore\vanilla.jks"
if (-not (Test-Path $Keystore)) {
    Write-Host "Generating local signing keystore..." -ForegroundColor Cyan
    & keytool -genkeypair -keystore $Keystore -storepass vanillaos -keypass vanillaos -alias vanilla -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=vanillaOS, O=Josh Clark"
}

$FinalApk = Join-Path $Root "dist\vanillaOS.apk"
& (Join-Path $Bt "apksigner.bat") sign --ks $Keystore --ks-pass pass:vanillaos --key-pass pass:vanillaos --out $FinalApk $AlignedApk

$sizeMb = [math]::Round((Get-Item $FinalApk).Length / 1MB, 2)
Write-Host "Built $FinalApk ($sizeMb MB)" -ForegroundColor Green
