# vanillaOS Multi-Platform TV Architecture (`v2.0+`)

vanillaOS started as an ad-free, editorial replacement shell for Amazon Fire TV. This directory lays the architectural foundation and platform starters to bring **vanillaOS's 9 themes, spring-driven motion, tactile audio, privacy controls, and `compassplate` launcher** to every major smart TV operating system:

- **Amazon Fire TV** (production — root `app/`)
- **Google TV & Android TV** (`platforms/android-tv-google-tv/`)
- **Apple TV / tvOS** (`platforms/apple-tv/`)
- **LG webOS** (`platforms/lg-webos/`)
- **Samsung Tizen TV** (`platforms/samsung-tizen/`)
- **Roku OS** (`platforms/roku-os/`)

---

## 1. Platform Capability Matrix

Smart TV platforms differ dramatically in how much OS control they grant third-party apps. vanillaOS adapts cleanly to each OS's security model rather than relying on fragile exploits:

| Capability | Fire OS (Android) | Google TV / Android TV | Apple TV (tvOS) | LG webOS | Samsung Tizen | Roku OS |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **Runtime / UI Stack** | Java + HW Canvas (`app/`) | Java + HW Canvas (`app/`) | SwiftUI (`tvOS 17+`) | HTML5 / CSS / JS (`web-shell`) | HTML5 / CSS / JS (`web-shell`) | BrightScript + SceneGraph |
| **True Home Button Takeover** | Yes (`AccessibilityService`) | Yes (`HOME` Role / `AccessibilityService`) | No (Sandbox; launches as Top Row Hub App) | Via Dev/Homebrew Quick-Access or Launch-on-Boot | Via Auto-Run / Smart Hub Pin | No (Home button is OS-reserved; Hub Channel) |
| **Enumerate & Launch Native Apps** | `PackageManager` | `PackageManager` | URL Schemes (`youtube://`, `nflx://`, `plex://`, etc.) | Luna `applicationManager/listLaunchPoints` & `launch` | `tizen.application.getAppsInfo()` & `launch()` | Roku ECP (`localhost:8060/query/apps` & `/launch/:id`) |
| **HDMI / TV Input Switching** | `TvInputManager` | `TvInputManager` | HDMI-CEC (`AVRouting` limited) | Luna `eim/getAllInputStatus` / `launch` | `tizen.tvwindow.setSource()` | ECP `/launch/tvinput.hdmi1` |
| **System-Wide DNS Ad Blocker** | Private DNS (DoT) via ADB | Private DNS (DoT) via ADB | Configuration Profile (`.mobileconfig` DoH/DoT) | Router / Network DNS (`Control D` / `AdGuard`) | Network DNS settings | Router-level DNS |
| **Built-in `compassplate` Player** | Native `WebView` PWA + Virtual Cursor | Native `WebView` PWA + Virtual Cursor | Companion / Stream Relay (tvOS has no `WKWebView`) | Embedded HTML5 / Full-screen Web App | Embedded HTML5 / Full-screen Web App | Native `Video` Node / Deep Link |
| **Installation / Sideload Method** | ADB over Wi-Fi (`vanilla.sh` / `install.bat`) | ADB over Wi-Fi (`install-androidtv.*`) | Xcode / Sideloadly / AltStore | LG Developer Mode + `ares-install` / Dev Manager | Tizen Studio Developer Mode + `.wgt` | Roku Developer Mode HTTP ZIP Upload |
| **Target Frame Rate** | Locked 60 fps | Locked 60–120 fps | Locked 60 fps | 60 fps (GPU-composited CSS) | 60 fps (GPU-composited CSS) | 60 fps (SceneGraph native) |

---

## 2. Shared Core Design System (`platforms/shared/`)

Rather than re-inventing colors, motion curves, and style metadata in five codebases, every platform pulls from a single canonical specification:

1. **`platforms/shared/themes.json`**
   - Defines all **9 official vanillaOS styles**:
     1. `vanilla` — **vanillaOS** (Editorial Liquid Glass · Creamy Keyboard SFX)
     2. `appletv` — **Apple TV** (tvOS Top Shelf · 3D Parallax & Bento Control Center)
     3. `wii` — **Wii Menu** (1:1 60fps Channels · Wavy Dock & Wii Audio)
     4. `carousel_flat` — **Carousel Flat** (Radial Icon Backdrop · Flat Dock)
     5. `carousel_3d` — **Carousel 3D** (Radial Icon Backdrop · 3D Curved Wheel)
     6. `noir` — **Cinema Noir** (Editorial Dark · Gold Accent & Left Rail)
     7. `xmb` — **PS XMB** (CrossMediaBar · Silk Wave)
     8. `retro` — **Retro CRT** (Scanlines · Phosphor Green Terminal)
     9. `nordic` — **Nordic Mist** (Warm Sand · Terracotta Editorial)
   - Specifies semantic color tokens (`bg`, `fg`, `dim`, `card`, `accent`, `accentText`, `border`), layout engine (`editorial`, `tvos`, `wii`, `carousel_flat`, `carousel_3d`, `noir`, `xmb`, `retro`, `nordic`), spring physics (`stiffness`, `damping`), and soundscape pack IDs.

2. **`platforms/shared/web-shell/`**
   - A lightweight, zero-dependency, 1080p TV-remote-first HTML5/CSS/JS shell shared directly by **LG webOS** and **Samsung Tizen** (and testable locally in any desktop browser).
   - Implements a clean platform adapter interface `window.VanillaPlatform`:
     ```js
     window.VanillaPlatform = {
       name: "webos" | "tizen" | "browser",
       listApps: async () => [{ id, label, sub, color, icon, url }],
       launchApp: async (app) => boolean,
       openUrl: (url) => void,
       exitApp: () => void
     };
     ```

---

## 3. Unified Motion & 60fps Performance Contract

Lessons learned from optimizing the Fire TV Wii Menu from ~30fps to a locked 60fps apply across all TV hardware (especially budget MediaTek/ARM SoCs in smart TVs):

- **Virtual 1080p Coordinate Space**: All layouts target `1920 × 1080` with uniform scaling to 720p or 4K outputs.
- **Zero Per-Frame Allocations**: Never allocate gradients, paths, formatted `Date` strings, or filtered app lists inside a `draw`/`requestAnimationFrame` loop. Pre-bake static layers (dock waves, chrome bezels, scanlines, channel cards) into GPU textures/bitmaps or composited CSS layers (`will-change: transform, opacity`).
- **Critically Damped Springs**:
  - Card focus lift: `stiffness = 280–300`, `damping = 21–24`
  - Row / page horizontal scroll: `stiffness = 180–210`, `damping = 23–26`
  - Focus pill glide: `stiffness = 280–320`, `damping = 28–30`
- **Reduced Motion Flag**: Every platform respects a persistent `reducedMotion` toggle that snaps springs instantly and disables ambient Ken Burns / GIF animation loops.

---

## 4. Unified Remote Control Key Matrix

| Logical Action | Android / Fire TV | Apple TV (Siri Remote) | LG webOS (`keyCode`) | Samsung Tizen (`keyCode`) | Roku OS (`key`) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Navigate** | `DPAD_UP/DOWN/LEFT/RIGHT` | Touch / Clickpad Swipe | `38 / 40 / 37 / 39` | `38 / 40 / 37 / 39` | `up / down / left / right` |
| **Select / Open** | `DPAD_CENTER` / `ENTER` | Clickpad Select | `13` | `13` | `OK` |
| **Back / Close** | `BACK` | Back (`<`) | `461` | `10009` | `back` |
| **Options / Menu** | `MENU` | Play/Pause or Hold Select | `457` (Info) / `403` (Red) | `10133` (Tools) / `403` (Red) | `options` (`*`) |
| **Quick Style / CC** | `SETTINGS` / Hold Home | Hold TV Button / Up-Dock | `404` (Green) | `404` (Green) | `replay` |
| **Page Prev / Next** | `MEDIA_REWIND` / `FAST_FORWARD` | Channel / Edge Swipe | `412 / 417` | `412 / 417` | `rewind / fastforward` |

---

## 5. Architecture Roadmap

1. **Phase 1 (Complete in this repo)**:
   - Production Fire TV APK (`app/`) with 9 themes, 60fps Wii cache, Apple TV theme, Control D / AdGuard / Mullvad DNS, and `compassplate` PWA + virtual cursor.
   - Universal Android TV / Google TV installer (`platforms/android-tv-google-tv/`) supporting `arm64-v8a` / universal devices.
   - Canonical `platforms/shared/themes.json` + runnable HTML5 `platforms/shared/web-shell/`.
   - Native starter projects for **Apple TV (SwiftUI)**, **LG webOS (Luna)**, **Samsung Tizen (WGT)**, and **Roku OS (SceneGraph)**.
2. **Phase 2 (Next Engineering Milestones)**:
   - Bundle `arm64-v8a` Vosk native libraries alongside `armeabi-v7a` so Android TV / Google TV 64-bit boxes (NVIDIA Shield, Google TV Streamer, Onn 4K Pro) get offline voice out of the box without ABI stripping.
   - Add WebOS / Tizen TV-icon extraction from system launchpoints and optional local companion server for tvOS `compassplate` stream handoff.
   - Publish signed community packages (`.apk`, `.ipk`, `.wgt`, `.zip`, `.ipa`) via CI.
