# vanillaOS for Google TV & Android TV

Because Google TV and Android TV share Android's Leanback runtime with Amazon Fire OS, **the full native vanillaOS 2.0 shell (`app/`) runs natively at 60–120 fps** on:

- **Google TV Streamer (4K)** & **Chromecast with Google TV (4K / HD)**
- **Onn 4K / Onn 4K Pro (Google TV)**
- **NVIDIA Shield TV / Shield TV Pro**
- **Sony Bravia, TCL, Hisense, and Philips Google TV / Android TV sets**

## Why a Dedicated Google TV / Android TV Installer?

1. **64-bit (`arm64-v8a`) Compatibility**: The stock Fire TV build (`dist/vanillaOS.apk`) bundles 32-bit `armeabi-v7a` native libraries for offline Vosk voice on Fire TV Sticks. Newer 64-bit-only Google TV devices (e.g., Google TV Streamer, Android 13/14 TVs) reject `armeabi-v7a`-only APKs with `INSTALL_FAILED_NO_MATCHING_ABIS`. This installer checks your TV's ABI automatically and builds a signed universal APK when needed.
2. **Stock Launcher Handling**: Instead of Amazon Fire TV OTA packages, this installer targets Google TV (`com.google.android.apps.tv.launcherx`) or Android TV (`com.google.android.tvlauncher`) and sets `vanillaOS` as the default `HOME` activity cleanly (fully reversible via `restore`).
3. **Zero Fire-OS-Only Assumptions**: Grants `WRITE_SECURE_SETTINGS`, `SYSTEM_ALERT_WINDOW`, `GET_USAGE_STATS`, enables the `HomeService` accessibility key-router, and configures system-wide Private DNS (`Control D`, `AdGuard`, or `Mullvad`).

## Quick Start

### 1. Enable USB / Network Debugging on your Google TV or Android TV
1. Open **Settings → System → About**.
2. Click **Android TV OS build** 7 times until *"You are now a developer!"* appears.
3. Go to **Settings → System → Developer options** and turn on **USB debugging** (or **Wireless debugging** / **Network debugging**).
4. Note your TV's IP address under **Settings → Network & Internet → your Wi-Fi**.

### 2. Install from macOS / Linux
```bash
./platforms/android-tv-google-tv/install-androidtv.sh connect 192.168.1.XXX
./platforms/android-tv-google-tv/install-androidtv.sh install
./platforms/android-tv-google-tv/install-androidtv.sh adblock controld
```

### 3. Install from Windows (PowerShell)
```powershell
powershell -ExecutionPolicy Bypass -File .\platforms\android-tv-google-tv\install-androidtv.ps1 connect 192.168.1.XXX
powershell -ExecutionPolicy Bypass -File .\platforms\android-tv-google-tv\install-androidtv.ps1 install
powershell -ExecutionPolicy Bypass -File .\platforms\android-tv-google-tv\install-androidtv.ps1 adblock controld
```

### 4. Optional: Disable Stock Google TV Home (Fully Reversible)
```bash
./platforms/android-tv-google-tv/install-androidtv.sh takeover
# To undo everything and restore stock Google TV:
./platforms/android-tv-google-tv/install-androidtv.sh restore
```
