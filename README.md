<div align="center">

<br />

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="assets/logo-dark.svg" />
  <source media="(prefers-color-scheme: light)" srcset="assets/logo-light.svg" />
  <img src="assets/logo-light.svg" alt="vanillaOS" height="72" />
</picture>

<br /><br />

**A calm, ad-free, 60fps TV launcher & multi-style home experience.**  
9 Complete Visual & Audio Styles · Liquid Glass · Apple TV · 60fps Wii Menu · Built-in `compassplate` · Unified macOS & Windows Installer

<p>
  <img src="https://img.shields.io/badge/version-2.0%20Multi--Style-111111?style=flat-square" alt="Version 2.0" />
  <img src="https://img.shields.io/badge/macOS%20%26%20Windows-Unified%20Installer-222222?style=flat-square" alt="macOS & Windows" />
  <img src="https://img.shields.io/badge/Fire%20TV-Native%20Production-0A84FF?style=flat-square" alt="Fire TV" />
  <img src="https://img.shields.io/badge/Google%20TV%20%2F%20Android%20TV-Native%20APK-30D158?style=flat-square" alt="Android TV" />
  <img src="https://img.shields.io/badge/tvOS%20%7C%20webOS%20%7C%20Tizen%20%7C%20Roku-Platform%20Editions-6E56CF?style=flat-square" alt="Multi-Platform" />
</p>

<p>
  <a href="#the-9-vanillaos-styles">9 Styles</a> •
  <a href="#built-in-compassplate-tv-web-app">compassplate</a> •
  <a href="#install-on-fire-tv-macos--windows">Fire TV Tutorial (Mac &amp; Windows)</a> •
  <a href="#dns-ad-blocker--privacy-shield">Ad Blocker</a> •
  <a href="#remote-controls">Remote Controls</a> •
  <a href="#multi-platform-tv-editions-platforms">Multi-Platform TV Editions</a> •
  <a href="#building-from-source">Build</a>
</p>

<br />

<img src="assets/home.png" alt="vanillaOS Home Screen" width="100%" />

</div>

---

## What is vanillaOS?

**vanillaOS** replaces bloated, ad-heavy smart TV home screens with a fast, spring-animated, hardware-accelerated TV shell built for your remote. Everything is drawn at a virtual 1080p resolution with critically damped spring physics, tactile audio feedback, a unified macOS + Windows installer, system-wide DNS ad blocking, on-device offline voice control, and a built-in headless web app launcher (**compassplate**).

- **Production Native Launcher** (`app/`): Amazon Fire TV (Fire OS 7+ / API 25+) and Google TV / Android TV.
- **Unified macOS & Windows Repo**: Both `install.command` (`scripts/vanilla.sh`, `scripts/build.sh`) and `install.bat` (`scripts/vanilla.ps1`, `scripts/build.ps1`) live in this single folder.
- **Multi-Platform TV Editions** (`platforms/`): Native starters and shared web shell for **Apple TV (tvOS)**, **Google TV / Android TV**, **LG webOS**, **Samsung Tizen**, and **Roku OS**.

---

## The 9 vanillaOS Styles

Open **Settings → Style** (or cycle **Style** right from Control Center) to switch layouts, animations, Control Center themes, and soundscapes on the fly. Your choice saves directly to your TV:

| # | Style | Visual & Interaction Design | Audio Profile |
| :-: | :--- | :--- | :--- |
| 1 | **vanillaOS** | Editorial liquid-glass launcher with light/dark mode, ambient hero poster, monochrome unfocused tiles, and split-pane Settings. | Muffled, creamy mechanical keyboard thocks (2-pole LP-filtered). |
| 2 | **Apple TV** | Full-bleed Top Shelf hero, centered frosted 6-app dock tray, 3D parallax card tilt + gliding specular sheen, peeking 6-column app grid, floating frosted left sidebar (`◀`), focusable top-right status pill (`▲`), and **Bento Control Center**. | Authentic tvOS navigation, click, back, and bump sounds. |
| 3 | **Wii Menu** | **60fps Fire TV optimized** 1:1 recreation with pre-baked GPU bitmap caches: 4×3 glossy channel grid, peeking page 2, wavy cyan bottom dock with 7-segment LCD clock, Wii pointing hand cursor, and rounded Channel Preview modal (`Wii Menu` / `Start`). | Authentic Wii SFX + Main Menu BGM (45% loop), Channel Preview BGM (45% loop), and Channel Intro chime on launch. |
| 4 | **Carousel Flat** | Clean deep-obsidian canvas with procedural radial-blurred app icon backdrop behind a smooth flat icon dock. | Soft harmonic glass chimes. |
| 5 | **Carousel 3D** | Borderless squircles rotating smoothly along a convex 3D horizon wheel over a procedural radial-blurred icon backdrop. | Soft harmonic glass chimes. |
| 6 | **Cinema Noir** | High-contrast dark editorial cinema layout with warm gold accents and a vertical left navigation rail. | Deep cinematic muted thuds. |
| 7 | **PS XMB** | Classic CrossMediaBar intersecting horizontal categories & vertical app column over an animated silk wave. | Crisp XMB cursor ticks. |
| 8 | **Retro CRT** | Phosphor-green scanline terminal aesthetic with sharp glowing frames and monospaced typography. | Classic chiptune bleeps. |
| 9 | **Nordic Mist** | Warm sand & terracotta Scandinavian gallery layout with clean typography and gentle elevation. | Warm organic wood taps. |

---

## Built-in `compassplate` TV Web App

`compassplate` (`https://play.wsgpolar.tech/beta/tv`) is pinned to Favorites out of the box with its real animated pixel-art compass icon:

- **Locked-Down Navigation & Popup Shield**: External redirects, ad popups, and untrusted hosts are blocked automatically inside `WebAppActivity` — only `compassplate` routes and its embedded stream players load.
- **TV Virtual Mouse Cursor Mode**: Embedded players (`cinesrc.st`) automatically engage a D-pad-driven on-screen cursor so you can press Pause, Fullscreen, Subtitles, Skip, and Settings with any standard TV remote. Press **Menu (☰)** inside `compassplate` at any time to toggle Cursor Mode manually.

---

## Install on Fire TV (macOS & Windows)

Both macOS and Windows installers live in this same folder — no separate downloads needed.

### Step 1 — Turn on ADB Debugging on your Fire TV
1. On your Fire TV, open **Settings → My Fire TV → About**.
2. Highlight your device name and press **Select / OK 7 times** until *"No need, you are already a developer"* appears.
3. Go back to **My Fire TV → Developer Options** and turn on:
   - **ADB Debugging** → **ON**
   - **Apps from Unknown Sources** (or **Install Unknown Apps**) → **ON**
4. Find your TV's IP address under **Settings → My Fire TV → About → Network** (e.g. `192.168.1.225`).

### Step 2 — Run the Unified Installer

#### Option A: macOS (Double-Click or Terminal)
- **Easy mode**: Double-click **`install.command`** in Finder to launch the interactive menu!
  *(If macOS prompts on first run, right-click `install.command` → **Open**, or run `chmod +x install.command`.)*
- **Terminal mode** (requires `brew install android-platform-tools` if `adb` isn't installed yet):
  ```bash
  ./scripts/vanilla.sh connect 192.168.1.225   # or omit IP to auto-scan your Wi-Fi
  ./scripts/vanilla.sh all                     # install + harden Fire TV + enable ad blocker
  ```

#### Option B: Windows (Double-Click or PowerShell)
- **Easy mode**: Double-click **`install.bat`** in File Explorer! It automatically downloads official Android Platform-Tools (`adb.exe`) if missing and opens the interactive setup menu.
- **PowerShell mode**:
  ```powershell
  powershell -ExecutionPolicy Bypass -File .\scripts\vanilla.ps1 connect 192.168.1.225
  powershell -ExecutionPolicy Bypass -File .\scripts\vanilla.ps1 all
  ```

> **Tip:** When your Fire TV pops up **"Allow USB debugging?"**, check **Always allow from this computer** and press **OK**.

### Step 3 — Update, Manage, or Restore Anytime

| Action | macOS / Linux (`./scripts/vanilla.sh`) | Windows (`.\scripts\vanilla.ps1`) |
| :--- | :--- | :--- |
| Interactive menu | `./scripts/vanilla.sh menu` (or `install.command`) | `install.bat` |
| Install / update APK only | `./scripts/vanilla.sh install` | `.\scripts\vanilla.ps1 install` |
| Full setup (install + harden + DNS) | `./scripts/vanilla.sh all` | `.\scripts\vanilla.ps1 all` |
| Set DNS ad blocker | `./scripts/vanilla.sh adblock controld` | `.\scripts\vanilla.ps1 adblock controld` |
| Check TV status | `./scripts/vanilla.sh status` | `.\scripts\vanilla.ps1 status` |
| **Restore stock Fire TV** | `./scripts/vanilla.sh restore` | `.\scripts\vanilla.ps1 restore` |

`restore` safely re-enables every package recorded in `state/changes.txt`, turns Private DNS off, and removes the Home accessibility takeover. You can then uninstall the app with `adb uninstall com.joshclark.vanillaos`.

---

## DNS Ad Blocker & Privacy Shield

System-wide DNS-over-TLS ad blocking works across every app on Fire TV & Android TV. Switch providers directly inside **Control Center → Ad blocker**, **Settings → Privacy & Shield**, or from the installer CLI:

| Provider | CLI Argument | DNS-over-TLS Hostname |
| :--- | :--- | :--- |
| **AdGuard DNS** | `adguard` | `dns.adguard-dns.com` |
| **Mullvad Adblock** | `mullvad` | `adblock.dns.mullvad.net` |
| **Control D (OISD)** | `controld` (or `oisd`) | `x-oisd.freedns.controld.com` |
| **Off** | `off` | Disabled |

Running `harden` also disables Fire TV OTA updater, Alexa background services, and Amazon telemetry packages (non-destructively, logged to `state/changes.txt` for one-command rollback) and enables `limit_ad_tracking`.

---

## Remote Controls

| Button | Behavior |
| :--- | :--- |
| **Home** | Opens vanillaOS immediately from any app. |
| **Hold Home** or **Settings (⚙)** | Opens the style-aware **Control Center** overlay (Bento Control Center on Apple TV). |
| **Menu (☰)** | Opens app options (Favorite, Move to front, Hide, App Info, Uninstall) — or toggles Virtual Cursor inside `compassplate`. |
| **Recents / Input keys** | Opens the Quick **Recent Apps** (with RAM cleaner) or **HDMI Inputs** panel. |
| **Hold Microphone** | On-device offline **Vosk** voice search & commands (*"open YouTube"*, *"switch to HDMI 1"*, *"sleep in 30 minutes"*, *"volume up"*). |
| **Apple TV Style Extras** | **`◀`** at left edge opens the Floating Sidebar · **`▲`** from dock focuses the Top-Right Status Pill (OK opens Bento CC) · **`▼`** scrolls into the full 6-column app grid. |
| **Wii Menu Style Extras** | **`OK`** opens Channel Preview modal (`▲▼` flips channels, `◀▶` switches `Wii Menu` / `Start`) · **`▼`** past row 3 enters the wavy bottom dock (`Wii` Settings, `SD` Search, `Mail` Control Center). |

---

## Multi-Platform TV Editions (`platforms/`)

Smart TV operating systems enforce very different sandboxing rules. vanillaOS adapts natively to each platform — see [`platforms/ARCHITECTURE.md`](platforms/ARCHITECTURE.md) for the full technical design, shared 9-style tokens ([`platforms/shared/themes.json`](platforms/shared/themes.json)), and remote key-mapping matrix.

| Platform | Folder | Runtime | Home Takeover? | How to Install / Run |
| :--- | :--- | :--- | :--- | :--- |
| **Amazon Fire TV** | [`app/`](app/) | Native Java + HW Canvas | **Yes** (Accessibility + Home) | `install.command` (Mac) / `install.bat` (Windows) |
| **Google TV & Android TV** | [`platforms/android-tv-google-tv/`](platforms/android-tv-google-tv/) | Native Java + HW Canvas (auto ABI-aware for 64-bit TVs) | **Yes** (`HOME` role / optional stock disable) | `./platforms/android-tv-google-tv/install-androidtv.sh` or `.ps1` |
| **Apple TV (tvOS 17+)** | [`platforms/apple-tv/`](platforms/apple-tv/) | Native SwiftUI (`VanillaOSApp.swift`) | Hub App (tvOS reserves Home) | Open `Sources/` in Xcode 15+ and run on paired Apple TV (or Sideloadly) |
| **LG webOS** | [`platforms/lg-webos/`](platforms/lg-webos/) | Shared 1080p HTML5 Shell + Luna `applicationManager` | Hub App / Quick Access pin | `./platforms/lg-webos/build-webos.sh` → `ares-install` (LG Dev Mode) |
| **Samsung Tizen** | [`platforms/samsung-tizen/`](platforms/samsung-tizen/) | Shared 1080p HTML5 Shell + `tizen.application` | Hub App (Smart Hub pin) | `./platforms/samsung-tizen/build-tizen.sh` → `tizen install` (Tizen Studio) |
| **Roku OS** | [`platforms/roku-os/`](platforms/roku-os/) | Native BrightScript + SceneGraph + ECP Launcher | Hub Channel (Roku reserves Home) | `./platforms/roku-os/build-roku.sh <ROKU-IP> <DEV-PASS>` |

> **Preview the Web Shell locally:** Open [`platforms/shared/web-shell/index.html`](platforms/shared/web-shell/index.html) in any desktop browser and navigate with Arrow keys, Enter, Backspace/Esc, and `M` to switch all 9 themes live.

---

## Building from Source

vanillaOS builds with **zero Gradle overhead** — just raw Android SDK tools (`aapt2`, `javac --release 8`, `d8`, `zipalign`, `apksigner`) targeting `minSdk 25` / `targetSdk 28`.

- **macOS / Linux**:
  ```bash
  ./scripts/build.sh
  # Output: dist/vanillaOS.apk
  ```
- **Windows (PowerShell)**:
  ```powershell
  powershell -ExecutionPolicy Bypass -File .\scripts\build.ps1
  # Output: dist\vanillaOS.apk
  ```

---

## Project Layout

```text
vanillaOS/
├── install.command                  # macOS one-click interactive installer
├── install.bat                      # Windows one-click interactive installer
├── app/                             # Native Android / Fire TV / Google TV source & resources
├── dist/vanillaOS.apk               # Pre-built signed APK ready to sideload
├── scripts/
│   ├── vanilla.sh / build.sh        # macOS & Linux installer + no-Gradle APK builder
│   └── vanilla.ps1 / build.ps1      # Windows PowerShell installer + no-Gradle APK builder
├── platforms/
│   ├── ARCHITECTURE.md              # Cross-platform technical blueprint & capability matrix
│   ├── shared/themes.json           # Canonical 9-style tokens, DNS list & compassplate config
│   ├── shared/web-shell/            # Runnable 1080p HTML5/CSS/JS TV shell (webOS & Tizen)
│   ├── android-tv-google-tv/        # Google TV & Android TV installers (.sh & .ps1)
│   ├── apple-tv/                    # SwiftUI tvOS 17+ starter app
│   ├── lg-webos/                    # LG webOS appinfo, Luna bridge & .ipk packager
│   ├── samsung-tizen/               # Samsung Tizen config.xml, bridge & .wgt packager
│   └── roku-os/                     # Roku BrightScript SceneGraph channel & ZIP sideloader
└── vendor/                          # Offline Vosk speech model & native JNI libs
```

---

## Credits

Originally created by **Josh Clark** (`com.joshclark.vanillaos`), expanded with multi-style themes, 60fps Wii Menu optimization, Apple TV theme, `compassplate`, Control D DNS, unified macOS/Windows tooling, and multi-platform TV editions.
