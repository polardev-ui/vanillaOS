<div align="center">

<br />

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="assets/logo-dark.svg" />
  <source media="(prefers-color-scheme: light)" srcset="assets/logo-light.svg" />
  <img src="assets/logo-light.svg" alt="vanillaOS" height="72" />
</picture>

<br /><br />

**A minimalist, ad-free TV home experience.**  
Monochrome · Liquid Glass · Spring-Physics Motion · 9 Visual Styles

<p>
  <img src="https://img.shields.io/badge/version-2.0%20multi--platform-111111?style=flat-square" alt="Version 2.0 multi-platform" />
  <img src="https://img.shields.io/badge/Fire%20TV-Native%20(Production)-222222?style=flat-square" alt="Fire TV Native" />
  <img src="https://img.shields.io/badge/Google%20TV%20%2F%20Android%20TV-Native%20(Android)-333333?style=flat-square" alt="Android TV" />
  <img src="https://img.shields.io/badge/Apple%20TV-tvOS%20Hub%20App-444444?style=flat-square" alt="Apple TV" />
  <img src="https://img.shields.io/badge/LG%20webOS-Web%20Hub%20App-555555?style=flat-square" alt="webOS" />
  <img src="https://img.shields.io/badge/Samsung%20Tizen-Web%20Hub%20App-666666?style=flat-square" alt="Tizen" />
  <img src="https://img.shields.io/badge/Roku-SceneGraph%20Hub%20Channel-777777?style=flat-square" alt="Roku" />
</p>

<p>
  <a href="#what-is-vanillaos">What it is</a> •
  <a href="#platform-support">Platform Support</a> •
  <a href="#fire-tv-tutorial-production">Fire TV</a> •
  <a href="#google-tv--android-tv-tutorial">Google TV / Android TV</a> •
  <a href="#apple-tv-tvos-tutorial">Apple TV</a> •
  <a href="#lg-webos-tutorial">LG webOS</a> •
  <a href="#samsung-tizen-tutorial">Samsung Tizen</a> •
  <a href="#roku-os-tutorial">Roku</a> •
  <a href="#building-from-source">Build</a>
</p>

<br />

<img src="assets/home.png" alt="vanillaOS Home Screen" width="100%" />

*vanillaOS started on Amazon Fire TV. v2 extends the vanillaOS design system to every major TV platform, with honest, platform-native implementations.*

</div>

---

## What is vanillaOS?

vanillaOS is a minimalist, ad-free TV home experience: a clean app launcher, quick controls, and a consistent visual language (9 themes, spring motion, tactile audio, `compassplate` web hub).

**Important reality check:** TV platforms have very different security models. vanillaOS can only replace the system home/launcher on platforms that allow it.

- On **Fire TV** (and most **Android TV / Google TV** devices), vanillaOS runs as a **real native launcher replacement** (Android APK + accessibility/home integration).
- On **Apple TV, LG webOS, Samsung Tizen, and Roku**, vanillaOS runs as a **hub app/channel** with the vanillaOS UI — **not** a system-wide skin or Home-button replacement, because those OSes do not allow third-party launchers.

This repo contains the production Fire TV app (`app/`), plus platform starters/ports in `platforms/`.

---

## Platform Support

| Platform | Status | What you get | Can replace Home? | System-wide ad blocking/hardening? | Install method |
|---|---|---|---|---|---|
| **Amazon Fire TV / Fire TV Stick** | **Production (native)** | Full vanillaOS shell: home, search, inputs, settings, overlays, ambient, offline voice | **Yes** (HOME + AccessibilityService) | **Yes** (ADB hardening + Private DNS) | ADB sideload (`install.command` / `install.bat` / `scripts/vanilla.*`) |
| **Google TV / Android TV** | **Native port (installer ready)** | Full Android vanillaOS shell, ABI-aware install, Private DNS, launcher takeover/restore | **Mostly** (HOME/role; OEM-dependent) | **Partial** (Private DNS via ADB; no Fire TV Amazon-package hardening) | ADB sideload (`platforms/android-tv-google-tv/`) |
| **Apple TV (tvOS 17+)** | **Starter (SwiftUI hub app)** | vanillaOS 9-theme hub UI, app launching via URL schemes | **No** (tvOS reserves Home) | **No** (use DNS profile at network/device level) | Xcode / Sideloadly (`platforms/apple-tv/`) |
| **LG webOS** | **Starter (web hub app)** | Shared 9-theme web shell, app/input launch via Luna bridge | **No official support** (pin/quick access; homebrew autostart is unofficial) | **No** (router/network DNS) | Developer Mode + `ares-install` (`platforms/lg-webos/`) |
| **Samsung Tizen** | **Starter (web hub app)** | Shared 9-theme web shell, Tizen app launch/list bridge | **No** (no third-party home replacement) | **No** (router/network DNS) | Developer Mode + Tizen Studio (`platforms/samsung-tizen/`) |
| **Roku OS** | **Starter (SceneGraph channel)** | Native 9-style hub, channel/input launch via ECP, style persisted | **No** (Roku reserves Home) | **No** (router/network DNS) | Developer Mode sideload (`platforms/roku-os/`) |

> **Samsung TV / Apple TV / Roku note:** There is no supported way to install an Android APK or "skin" the system home screen on Tizen, tvOS, or Roku. The v2 ports in this repo are the correct native/web-app approach for those platforms.

See also: [`platforms/ARCHITECTURE.md`](platforms/ARCHITECTURE.md) and [`platforms/PORTING_DESIGN.md`](platforms/PORTING_DESIGN.md).

---

## The 9 vanillaOS Styles

All platforms target the same 9 visual styles (defined in [`platforms/shared/themes.json`](platforms/shared/themes.json)):

1. **vanillaOS** — Liquid Glass / editorial
2. **Apple TV** — tvOS top-shelf / parallax feel
3. **Wii Menu** — classic channel grid / wavy dock
4. **Carousel Flat** — radial backdrop / flat dock
5. **Carousel 3D** — radial backdrop / 3D wheel
6. **Cinema Noir** — editorial dark / gold accent
7. **PS XMB** — cross-media bar / silk wave
8. **Retro CRT** — scanlines / phosphor green
9. **Nordic Mist** — warm sand / terracotta

---

## Fire TV Tutorial (Production)

This is the full vanillaOS experience (launcher replacement, overlays, inputs, offline voice, hardening).

### What you need
- An **Amazon Fire TV / Fire TV Stick / Fire TV Cube** (Fire OS 7+ / Android API 25+).
- A computer on the same Wi-Fi network (macOS, Windows, or Linux).
- The prebuilt APK is already in this repo: `dist/vanillaOS.apk`.

### 1. Enable ADB Debugging on Fire TV
1. **Settings → My Fire TV → About**.
2. Highlight your device name and press **Select/OK 7 times** to enable Developer Options.
3. Go back to **My Fire TV → Developer Options**.
4. Turn **ADB Debugging ON**.
5. Turn **Apps from Unknown Sources / Install unknown apps ON** (if shown).

### 2. Find your Fire TV IP
- **Settings → My Fire TV → About → Network** (note the IP address).

### 3. Install (easy)

**macOS (double-click):** run `install.command` and follow the prompts.

**Windows (double-click):** run `install.bat` and follow the prompts (it can auto-download ADB).

**macOS/Linux terminal:**
```bash
git clone https://github.com/polardev-ui/vanillaOS.git
cd vanillaOS
./scripts/vanilla.sh connect 192.168.1.50   # or omit IP on macOS to auto-scan
./scripts/vanilla.sh all
```

When the TV shows **"Allow USB debugging?"**, check **Always allow** and press **OK**.

### 4. What `all` does
`./scripts/vanilla.sh all` runs:
1. **install** — sideloads APK, grants required permissions, enables `HomeService`, launches vanillaOS, pushes offline Vosk model.
2. **harden** — disables Amazon OTA/Alexa/telemetry packages that exist on your device (recorded to `state/changes.txt`).
3. **adblock adguard** — enables Private DNS ad blocking (`dns.adguard-dns.com`).

Useful commands:
```bash
./scripts/vanilla.sh status
./scripts/vanilla.sh adblock controld   # or: adguard | mullvad | off
./scripts/vanilla.sh restore             # undo package changes + DNS + Home takeover
./scripts/vanilla.sh shot                # screenshot to state/screen.png
```

### 5. Fire TV remote basics
- **Home**: opens vanillaOS.
- **Hold Home / Settings key**: vanillaOS Quick Settings overlay.
- **Menu (☰)** on a tile: favorite/move/hide/app info/uninstall.
- **Back**: navigate up.
- **Mic (hold, speak, release)**: offline voice (Vosk, on-device).

### 6. Restore to stock Fire TV
```bash
./scripts/vanilla.sh restore
adb uninstall com.joshclark.vanillaos
```
`restore` re-enables packages recorded in `state/changes.txt`, turns Private DNS off, and removes the Home accessibility takeover.

---

## Google TV / Android TV Tutorial

This uses the native Android vanillaOS app (`app/`) with a Google/Android TV–specific installer. It handles 64-bit-only devices (e.g. Google TV Streamer) by repackaging a universal APK when needed.

### What you need
- A Google TV / Android TV device (Chromecast with Google TV, Google TV Streamer, NVIDIA Shield, Onn, Sony/TCL/Hisense/Philips Google TV, etc.).
- ADB on your computer.
- TV and computer on the same network.

### 1. Enable developer debugging
1. **Settings → System → About**.
2. Select **Android TV OS build** (or similar) **7 times** until Developer options are enabled.
3. **Settings → System → Developer options** → enable **USB debugging** / **Network debugging**.
4. Note your TV IP under **Settings → Network & Internet**.

### 2. Connect and install

**macOS / Linux:**
```bash
./platforms/android-tv-google-tv/install-androidtv.sh connect 192.168.1.XXX
./platforms/android-tv-google-tv/install-androidtv.sh install
./platforms/android-tv-google-tv/install-androidtv.sh adblock controld
```

**Windows (PowerShell):**
```powershell
powershell -ExecutionPolicy Bypass -File .\platforms\android-tv-google-tv\install-androidtv.ps1 connect 192.168.1.XXX
powershell -ExecutionPolicy Bypass -File .\platforms\android-tv-google-tv\install-androidtv.ps1 install
powershell -ExecutionPolicy Bypass -File .\platforms\android-tv-google-tv\install-androidtv.ps1 adblock controld
```

### 3. Optional: replace stock launcher (reversible)
```bash
./platforms/android-tv-google-tv/install-androidtv.sh takeover
# Undo:
./platforms/android-tv-google-tv/install-androidtv.sh restore
```

### Notes / limits
- Fire TV–specific hardening (disabling Amazon packages) does **not** apply to Google TV; the Android TV installer manages launcher/DNS/accessibility only.
- Some OEM Google TV builds restrict default-launcher changes. If `takeover` doesn't stick, set vanillaOS as the Home app from system settings where available.
- Offline Vosk voice is packaged for `armeabi-v7a` in the stock APK; the Android TV installer can install a universal APK on 64-bit-only devices (voice native support for arm64 is a v2 follow-up).

---

## Apple TV (tvOS) Tutorial

**This is a hub app, not a system skin.** tvOS does not allow third-party Home replacements or system UI skins.

### What you get
- A native SwiftUI vanillaOS hub with the 9-style design direction.
- App launch via URL schemes (YouTube/Netflix/Disney+/Prime Video/Plex/Infuse/Spotify/Twitch where installed).
- `compassplate` handoff design (tvOS has no public `WKWebView`; native playback uses AVPlayer/stream handoff).

### Build / sideload
1. Open **Xcode 15+** on macOS.
2. Create a new **tvOS App** project named `vanillaOS`.
3. Replace generated Swift files with files from `platforms/apple-tv/Sources/`.
4. In `Info.plist`, add `LSApplicationQueriesSchemes` for: `youtube`, `nflx`, `disneyplus`, `aiv`, `plex`, `infuse`, `spotify`, `twitch`.
5. Pair Apple TV in **Xcode → Window → Devices and Simulators** (on Apple TV: **Settings → Remotes and Devices → Remote App and Devices**).
6. Select the Apple TV target and press **⌘R** (or archive and sideload via Sideloadly/AltStore workflow).

### Limits
- No Home button takeover.
- No system-wide ad blocking from the app. (Use a DNS profile / network DNS if desired.)
- No embedded web browser equivalent to Android `WebView`; `compassplate` uses native handoff.

---

## LG webOS Tutorial

**This is a developer-mode web hub app, not an official LG launcher replacement.**

### What you get
- The shared vanillaOS web shell (`platforms/shared/web-shell/`) packaged for webOS.
- 9 visual styles, D-pad remote navigation, style persistence.
- App launching via webOS Luna service bridge (`applicationManager`).

### Build / install
1. Install **Developer Mode** app from LG Content Store and sign in.
2. Enable **Dev Mode Status** and **Key Server** on the TV.
3. Install webOS CLI:
   ```bash
   npm install -g @webos-tools/cli
   ```
4. Set up device (example name `lgtv`):
   ```bash
   ares-setup-device
   ```
5. Build and install:
   ```bash
   ./platforms/lg-webos/build-webos.sh
   ares-install -d lgtv platforms/lg-webos/dist/com.joshclark.vanillaos_2.0.0_all.ipk
   ares-launch -d lgtv com.joshclark.vanillaos
   ```

### Limits
- No supported system home-screen replacement.
- No system-wide ad blocking/hardening from the app (use router/network DNS).
- Some Luna services vary by webOS version/region; dev-mode permissions may be required.

---

## Samsung Tizen Tutorial

**This is a developer-mode web hub app, not a Samsung system skin.** Samsung Tizen TVs cannot install Android APKs and do not support third-party launcher replacements.

### What you get
- The shared vanillaOS web shell packaged as a Tizen `.wgt`.
- 9 visual styles, remote key handling, app launch/list via `tizen.application`.

### Build / install
1. On the Samsung TV, open **Apps** and press **`1 2 3 4 5`** on the remote.
2. Enable **Developer Mode**, enter your PC's IP address, then reboot the TV.
3. Install **Tizen Studio** (with TV extensions) and configure Samsung certificates.
4. Connect to TV:
   ```bash
   sdb connect <TV-IP>:26101
   ```
5. Build and install:
   ```bash
   ./platforms/samsung-tizen/build-tizen.sh
   tizen install -n vanillaOS.wgt -t <TV-DEVICE-NAME> -- platforms/samsung-tizen/dist
   ```

### Limits
- No Home screen replacement / no system UI skin.
- No Android APK support.
- No system-wide ad blocking from the app (use router/network DNS).
- Sideloading requires Developer Mode and may need periodic re-authorization depending on TV firmware.

---

## Roku OS Tutorial

**This is a sideloaded hub channel, not a Roku home replacement.** Roku reserves the Home button.

### What you get
- Native SceneGraph vanillaOS-style hub.
- 9 styles (press **`*` / Options** to cycle), persisted in Roku registry.
- Launches channels/inputs via local ECP.

### 1. Enable Roku Developer Mode
On the Roku remote, press:
`Home ×3, Up ×2, Right, Left, Right, Left, Right`

Enable the installer, set a developer password, and reboot. Note the Roku IP shown on the dev screen.

### 2. Build / sideload
```bash
# Build package
./platforms/roku-os/build-roku.sh

# Build + upload directly to Roku
./platforms/roku-os/build-roku.sh 192.168.1.XXX your_dev_password
```

The package output is: `platforms/roku-os/dist/vanillaOS-roku.zip`.

### 3. Allow local ECP launches (recommended on newer Roku OS)
If channel launching is blocked, enable:
**Settings → System → Advanced system settings → Control by mobile apps → Network access: Permissive**.

### Limits
- No Home replacement.
- No system ad blocking.
- Channel IDs vary by region/install; the starter includes common IDs and can be extended to discover installed apps via ECP.

---

## Building from Source

### Fire TV / Android (main APK)
```bash
./scripts/build.sh
# output: dist/vanillaOS.apk
```

Build uses raw Android SDK tools (`aapt2`, `javac`/`d8`, `zipalign`, `apksigner`) — no Gradle required. See [`scripts/build.sh`](scripts/build.sh).

Windows build:
```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\build.ps1
```

### Platform packages
- Android TV / Google TV: use `platforms/android-tv-google-tv/install-androidtv.*` (it can repack/install).
- webOS: `./platforms/lg-webos/build-webos.sh`
- Tizen: `./platforms/samsung-tizen/build-tizen.sh`
- Roku: `./platforms/roku-os/build-roku.sh`
- Apple TV: build via Xcode from `platforms/apple-tv/Sources/`.

---

## Privacy & Hardening (Fire TV / Android TV)

Fire TV hardening (via `scripts/vanilla.sh harden`) can disable Amazon OTA/Alexa/telemetry packages *when present* and records changes to `state/changes.txt` for rollback. It also sets `limit_ad_tracking`.

DNS ad blocking options:
- **Control D**: `x-oisd.freedns.controld.com` (Android TV installer default)
- **AdGuard**: `dns.adguard-dns.com` (Fire TV script default)
- **Mullvad**: `adblock.dns.mullvad.net`

On non-Android TV platforms, use your router/network DNS or a platform-supported DNS profile (Apple TV). vanillaOS does not bypass platform security.

---

## Project Layout

```text
app/                         Fire TV / Android native app (production)
assets/                      Screenshots / branding
dist/                        Built APK(s)
platforms/
  ARCHITECTURE.md            Platform capability matrix & roadmap
  PORTING_DESIGN.md          v2 multi-platform design (this porting pass)
  shared/themes.json         Canonical 9-style tokens
  shared/web-shell/          Shared HTML/CSS/JS TV shell (webOS/Tizen/preview)
  android-tv-google-tv/      Android TV / Google TV installers
  apple-tv/                  tvOS SwiftUI starter
  lg-webos/                  webOS wrapper + Luna bridge
  samsung-tizen/             Tizen wrapper + bridge
  roku-os/                   Roku SceneGraph channel
scripts/                     Fire TV build/install/harden scripts
vendor/                      Vosk voice model/libs
```

---

## Contributing

When adding platform behavior, keep the docs honest about OS limits. Prefer native implementations where they matter (Android/tvOS/Roku), and shared tokens/shell where they make sense (webOS/Tizen).

If you pick up a platform TODO, update both the platform README and [`platforms/PORTING_DESIGN.md`](platforms/PORTING_DESIGN.md).
