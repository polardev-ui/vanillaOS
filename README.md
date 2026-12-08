<div align="center">

<br />

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="assets/logo-dark.svg" />
  <source media="(prefers-color-scheme: light)" srcset="assets/logo-light.svg" />
  <img src="assets/logo-light.svg" alt="vanillaOS" height="72" />
</picture>

<br /><br />

**A minimalist, ad-free replacement for the Amazon Fire TV experience.**  
Monochrome · Liquid Glass · Spring-Physics Motion · 100% On-Device Voice

<p>
  <img src="https://img.shields.io/badge/version-1.5-111111?style=flat-square" alt="Version 1.5" />
  <img src="https://img.shields.io/badge/platform-Fire%20OS%20(API%2025%2B)-222222?style=flat-square" alt="Fire OS API 25+" />
  <img src="https://img.shields.io/badge/build-No%20Gradle-333333?style=flat-square" alt="No Gradle" />
  <img src="https://img.shields.io/badge/voice-Offline%20Vosk-444444?style=flat-square" alt="Offline Voice" />
  <img src="https://img.shields.io/badge/uninstall-Fully%20Reversible-111111?style=flat-square" alt="Fully Reversible" />
</p>

<p>
  <a href="#features">Features</a> •
  <a href="#install-on-your-fire-tv">Install Guide</a> •
  <a href="#on-device-voice">Voice</a> •
  <a href="#remote-controls">Remote</a> •
  <a href="#privacy--hardening">Privacy</a> •
  <a href="#building-from-source">Build</a> •
  <a href="#restoring-to-stock">Restore</a>
</p>

<br />

<img src="assets/home.png" alt="vanillaOS Home Screen" width="100%" />

*By Josh Clark — originally built for TCL Fire TV Edition TVs, works on Amazon Fire TV devices running Fire OS 7+.*

</div>

---

## What is vanillaOS?

Amazon Fire TV bootloaders are locked, so the underlying Fire OS kernel can't be flashed away. **vanillaOS** replaces everything you actually *see and touch* instead — the home screen, app drawer, search, settings, Quick Settings Control Center, volume HUD, screen saver, and voice assistant.

An Accessibility Service takes over the Home, Settings, Recents, Input, and Mic buttons, while the companion hardening script shuts off Amazon's forced updates, Alexa listening, and telemetry, and enables system-wide DNS ad blocking. Every change is logged and **100% reversible** with one command.

---

## Screenshots

<table>
  <tr>
    <td width="50%">
      <img src="assets/quick-settings.png" alt="Quick Settings Control Center" />
      <p align="center"><b>Quick Settings Overlay</b> — volume, ad blocker, sleep timer, theme, inputs & network over any app</p>
    </td>
    <td width="50%">
      <img src="assets/search.png" alt="Search and Glass Keyboard" />
      <p align="center"><b>Live Search</b> — instant app search with a docked frosted-glass keyboard</p>
    </td>
  </tr>
  <tr>
    <td width="50%">
      <img src="assets/voice.png" alt="On-Device Offline Voice" />
      <p align="center"><b>On-Device Voice</b> — offline Vosk recognition with live waveform; audio never leaves your TV</p>
    </td>
    <td width="50%">
      <img src="assets/ambient.png" alt="Ambient Screen Saver" />
      <p align="center"><b>Ambient Mode</b> — clean, ad-free screen saver replacing Fire TV's ad-filled ambient display</p>
    </td>
  </tr>
</table>

---

## Features

- **Home Screen** — Large hero banner with a sharp preview card of the focused app or input, time since last opened, subtle light-sweep and tilt physics, and rows for **Favorites**, **Recent** (powered by real TV-wide usage stats), **Inputs** (live HDMI status: *Connected*, *Standby*, or *Empty*), and **All Apps**.
- **Search** — Instant app filtering with a custom frosted-glass on-screen keyboard docked to the bottom.
- **Native Inputs** — HDMI and AV play inside vanillaOS's own full-screen input player. Antenna launches Fire TV Live TV (the only package permitted to tune broadcast channels).
- **Native Settings** — Built-in **Network** (nearby Wi-Fi scan & password entry), **Bluetooth** (paired devices, battery levels, pairing), **Display & Sound**, **Appearance** (Dark/Light), **Privacy & Shield**, **Remote & Home**, **Apps**, **System**, and **About**.
- **System-Wide Overlay Panels** — Glass panels that work over *any* app: Quick Settings (`Settings` key or hold `Home`), Recent Apps (`Recents` key), Inputs (`Input` key), and a custom volume HUD.
- **Ad-Free Screen Saver** — Replaces Fire TV's ad-heavy Ambient Experience with a minimal clock screen saver (toggle anytime in *Settings → Display & sound*).
- **Procedural Audio** — All UI click/navigation sounds and the startup animation chime are synthesized directly inside the app.
- **100% Offline Voice** — Hold the remote's mic button to open apps, switch HDMI inputs, toggle dark mode, adjust volume, or search — powered locally by Vosk with zero cloud calls.

---

## Install on Your Fire TV

You do **not** need root, an unlocked bootloader, or Android Studio. The prebuilt APK (`dist/vanillaOS.apk`) and offline voice model (`vendor/model`) are already included in this repo.

### Prerequisites

- An **Amazon Fire TV** (Fire TV Edition TV, Fire TV Stick, or Fire TV Cube on Fire OS 7+ / Android API 25+).
- A **computer on the same Wi-Fi network** as your TV (macOS, Linux, or Windows with Git Bash / WSL).
- **ADB** (`Android Platform Tools`) installed on your computer:
  - **macOS:** `brew install android-platform-tools`
  - **Ubuntu / Debian:** `sudo apt install adb`
  - **Windows:** `winget install Google.PlatformTools` (or download from [Android Developer Tools](https://developer.android.com/tools/releases/platform-tools))

---

### Step 1: Enable ADB Debugging on your Fire TV

1. On your Fire TV, open **Settings** → **My Fire TV** → **About**.
2. Highlight your TV / Fire TV device name at the top and press the **Select (OK)** button **7 times** until it says *"No need, you are already a developer."*
3. Press **Back** once — a new **Developer Options** menu will now appear under **My Fire TV**.
4. Open **Developer Options** and enable:
   - **ADB Debugging** → **ON**
   - **Apps from Unknown Sources** (or *Install Unknown Apps*) → **ON**

---

### Step 2: Find your Fire TV's IP address

1. On your Fire TV, go to **Settings** → **My Fire TV** → **About** → **Network**.
2. Note the **IP Address** (for example, `192.168.1.50`).

> **Tip (macOS):** You can skip looking it up — `./scripts/vanilla.sh connect` will automatically scan your local subnet for a Fire TV listening on port `5555`.

---

### Step 3: Clone the repo and connect

```bash
git clone https://github.com/polardev-ui/vanillaOS.git
cd vanillaOS

# Connect to your Fire TV (replace with your TV's IP, or omit on macOS to auto-discover)
./scripts/vanilla.sh connect 192.168.1.50
```

**Look at your TV screen:** an **"Allow USB debugging?"** prompt will appear.  
Check **"Always allow from this computer"** and select **OK**.

Verify the connection says `device` (not `unauthorized` or `offline`). If it says `unauthorized`, approve the prompt on your TV and re-run `./scripts/vanilla.sh connect <ip>`.

---

### Step 4: Install vanillaOS

Run the all-in-one setup command:

```bash
./scripts/vanilla.sh all
```

This does three things in order:
1. **`install`** — Sideloads `dist/vanillaOS.apk`, grants the required ADB-only permissions (`WRITE_SECURE_SETTINGS`, `SYSTEM_ALERT_WINDOW`, `GET_USAGE_STATS`, `RECORD_AUDIO`, `READ_LOGS`, location for Wi-Fi scanning), enables the `HomeService` accessibility service, launches vanillaOS, and pushes the offline Vosk voice model to `/sdcard/vanillaOS/vosk-model`.
2. **`harden`** — Disables Amazon OTA update packages, Alexa services, and telemetry/metrics packages (skipping any package not present on your device), and sets `limit_ad_tracking` to `1`. Every disabled package is recorded in `state/changes.txt` so it can be cleanly undone.
3. **`adblock adguard`** — Configures Android Private DNS (DNS-over-TLS) to `dns.adguard-dns.com` for system-wide ad blocking across all apps.

> **Prefer to pick and choose?** Run only the steps you want:
> ```bash
> ./scripts/vanilla.sh install          # Launcher + permissions + offline voice only
> ./scripts/vanilla.sh harden           # Disable OTAs, Alexa & telemetry
> ./scripts/vanilla.sh adblock mullvad  # Use Mullvad DNS instead of AdGuard (or: adblock off)
> ```

Press **Home** on your remote — you're in **vanillaOS**.

<details>
<summary><b>Manual ADB install (Windows Command Prompt / PowerShell without bash)</b></summary>

If you're on Windows without Git Bash or WSL, run these commands from the repo root:

```powershell
# 1. Connect (accept the prompt on your TV)
adb connect 192.168.1.50:5555

# 2. Install the APK
adb -s 192.168.1.50:5555 install -r dist/vanillaOS.apk

# 3. Grant permissions
adb -s 192.168.1.50:5555 shell pm grant com.joshclark.vanillaos android.permission.WRITE_SECURE_SETTINGS
adb -s 192.168.1.50:5555 shell appops set com.joshclark.vanillaos SYSTEM_ALERT_WINDOW allow
adb -s 192.168.1.50:5555 shell appops set com.joshclark.vanillaos GET_USAGE_STATS allow
adb -s 192.168.1.50:5555 shell appops set com.joshclark.vanillaos WRITE_SETTINGS allow
adb -s 192.168.1.50:5555 shell pm grant com.joshclark.vanillaos android.permission.RECORD_AUDIO
adb -s 192.168.1.50:5555 shell pm grant com.joshclark.vanillaos android.permission.READ_EXTERNAL_STORAGE
adb -s 192.168.1.50:5555 shell pm grant com.joshclark.vanillaos android.permission.READ_LOGS
adb -s 192.168.1.50:5555 shell pm grant com.joshclark.vanillaos android.permission.ACCESS_FINE_LOCATION
adb -s 192.168.1.50:5555 shell pm grant com.joshclark.vanillaos android.permission.ACCESS_COARSE_LOCATION

# 4. Enable Home takeover accessibility service & launch
adb -s 192.168.1.50:5555 shell settings put secure enabled_accessibility_services com.joshclark.vanillaos/com.joshclark.vanillaos.HomeService
adb -s 192.168.1.50:5555 shell settings put secure accessibility_enabled 1
adb -s 192.168.1.50:5555 shell am start -n com.joshclark.vanillaos/.MainActivity

# 5. Push the offline voice model
adb -s 192.168.1.50:5555 shell mkdir -p /sdcard/vanillaOS/vosk-model
adb -s 192.168.1.50:5555 push vendor/model/vosk-model-small-en-us-0.15/. /sdcard/vanillaOS/vosk-model/

# 6. Optional: system-wide AdGuard DNS ad blocker
adb -s 192.168.1.50:5555 shell settings put global private_dns_specifier dns.adguard-dns.com
adb -s 192.168.1.50:5555 shell settings put global private_dns_mode hostname
```

</details>

---

## On-Device Voice

Hold the remote's **Mic / Alexa** button, speak, and release. Speech recognition runs 100% offline on the TV using [Vosk](https://alphacephei.com/vosk/) (`vosk-model-small-en-us-0.15`). Audio never leaves your TV, and the microphone is only open while the button is held.

| Category | Example Commands |
| :--- | :--- |
| **Apps** | `"Netflix"`, `"open YouTube"`, `"open settings"`, `"recent apps"` |
| **Inputs** | `"HDMI one"`, `"switch to composite"`, `"antenna"` |
| **Search** | `"search for disney"` *(or say anything unrecognized to search)* |
| **System** | `"wifi"`, `"bluetooth"`, `"dark mode"`, `"volume up"`, `"mute"`, `"sleep"`, `"go home"` |

---

## Remote Controls

| Button | Action |
| :--- | :--- |
| **Home** | Return to vanillaOS |
| **Hold Home** or **Settings** | Open Control Center (volume, ad blocker, sleep timer, theme, inputs, network) |
| **Menu (`☰`)** on any tile | Favorite, move to front, hide, app info, or uninstall |
| **Recents** | Open Recent Apps overlay |
| **Input** | Open HDMI / AV / Antenna switcher overlay |
| **Hold Mic** | On-device offline voice command |
| **Back** | Jump up to the top navigation pill bar |

---

## Privacy & Hardening

When you run `./scripts/vanilla.sh harden` and `adblock`:

| Area | What Changes |
| :--- | :--- |
| **OTA Updates** | Disables `com.amazon.device.software.ota`, `ota.override`, and `forcedotaupdater.v2` |
| **Alexa & Listening** | Disables `vizzini`, Alexa media player, notifications, `hedwig`, and `tcomm`; intercepts the voice key |
| **Telemetry & Ads** | Disables Amazon metrics, crash manager, logger, `logan`, `wirelessmetrics`, `kso`, and `precog`; sets `limit_ad_tracking = 1` |
| **Network Ad Blocking** | Sets Private DNS (DNS-over-TLS) to `dns.adguard-dns.com` (AdGuard) or `adblock.dns.mullvad.net` (Mullvad), or any custom DoT hostname |

**Safety guarantees:**
- Packages not installed on your TV are automatically skipped.
- The stock Fire TV launcher, system settings, Live TV / inputs, keyboard, and setup packages are **never touched**, so you can never soft-brick your TV.

---

## Script Reference

```bash
./scripts/vanilla.sh find                       # Scan local network for Fire TVs on :5555 (macOS)
./scripts/vanilla.sh connect [ip]               # Connect via ADB and save target IP
./scripts/vanilla.sh all                        # Install + harden + AdGuard DNS ad blocker
./scripts/vanilla.sh install                    # Build (if needed), install APK, grant perms, push voice model
./scripts/vanilla.sh harden                     # Disable OTAs, Alexa & telemetry (logged to state/changes.txt)
./scripts/vanilla.sh adblock [adguard|mullvad|off|<host>]
./scripts/vanilla.sh status                     # Show device model, Fire OS version, service, DNS & disabled packages
./scripts/vanilla.sh shot [path.png]            # Capture a PNG screenshot from the TV
./scripts/vanilla.sh restore                    # Undo all package changes, disable Private DNS, release Home key
```

---

## Building from Source

vanillaOS builds with **zero Gradle** — just raw Android SDK tools (`aapt2`, `d8`, `zipalign`, `apksigner`) and `javac` (JDK 11+).

```bash
# Ensure ANDROID_HOME (or ANDROID_SDK_ROOT) points to your Android SDK
export ANDROID_HOME="$HOME/Library/Android/sdk"

./scripts/build.sh
# -> Built dist/vanillaOS.apk
```

---

## Restoring to Stock

Want to go back to the stock Fire TV interface? Everything vanillaOS changed can be undone in seconds:

```bash
./scripts/vanilla.sh restore
adb uninstall com.joshclark.vanillaos
```

`restore` reads `state/changes.txt` to re-enable every package it disabled, turns Private DNS filtering off, and removes the Home button accessibility takeover.

---

## Troubleshooting

<details>
<summary><b><code>adb</code> says <code>unauthorized</code></b></summary>

Look at your TV screen for the **"Allow USB debugging?"** dialog, check *"Always allow from this computer"*, and click **OK**. If the prompt didn't appear, toggle **ADB Debugging** OFF and back ON in *Settings → My Fire TV → Developer Options*, then run `./scripts/vanilla.sh connect <ip>` again.

</details>

<details>
<summary><b>Connection refused on port 5555</b></summary>

Make sure your computer and Fire TV are on the same Wi-Fi network/subnet (not a guest network with client isolation), and double-check that **ADB Debugging** is enabled under **Developer Options**.

</details>

<details>
<summary><b>Voice says "Voice model not installed"</b></summary>

Run `./scripts/vanilla.sh install` while connected — it checks for `/sdcard/vanillaOS/vosk-model/am/final.mdl` and pushes `vendor/model/vosk-model-small-en-us-0.15` automatically.

</details>

<details>
<summary><b>Works on Fire TV Sticks / Cubes, or only TCL Fire TVs?</b></summary>

It was built and tuned on a TCL Fire TV Edition TV, so TV-specific features like HDMI/AV input tiles apply to Fire TV Edition TVs. The launcher, search, settings, Quick Settings Control Center, offline voice, hardening, and ad blocking work across Fire OS 7+ Fire TV devices (and any TV-only packages not present on your device are safely skipped).

</details>
