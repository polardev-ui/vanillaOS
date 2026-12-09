# vanillaOS 2.0 Porting Design (Multi-TV)

This document picks up the multi-platform work already started in `platforms/` and defines the design for bringing vanillaOS from Fire TV (production) to Apple TV, Google TV / Android TV, LG webOS, Samsung Tizen, and Roku OS.

## Reality check (platform limits)

vanillaOS 1.x is a **Fire OS / Android launcher replacement**. It works because Fire OS exposes the hooks it needs: a `HOME` activity, an `AccessibilityService` for key interception, Android TV input APIs, `pm`/`appops` via ADB, and Private DNS settings. Other TV platforms do **not** expose equivalent control.

| Platform | What "vanillaOS" can honestly be | Home/launcher replacement? | System ad-block/hardening? | Native app/input control |
|---|---|---|---|---|
| Fire TV (Fire OS) | Full native shell (production) | Yes (AccessibilityService + HOME) | Yes (ADB hardening + Private DNS) | Yes (PackageManager, TvInputManager) |
| Google TV / Android TV | Full native shell (Android port) | Mostly (HOME role / launcher; varies by OEM) | Yes (Private DNS via ADB; no Amazon-package hardening) | Yes (PackageManager, TvInputManager) |
| Apple TV (tvOS) | Hub app / top-row launcher experience | **No** (tvOS reserves Home) | **No system-wide** (use DNS profile on network/device where supported) | Limited (URL schemes only) |
| LG webOS | Web hub app (developer/homebrew) | **Not supported officially** (can be pinned/quick-launched; homebrew autostart is unofficial) | **No system-wide from app** (router/network DNS) | Partial (Luna launch/input APIs in dev mode) |
| Samsung Tizen | Web hub app (developer) | **Not supported officially** (no third-party home replacement) | **No system-wide from app** (router/network DNS) | Partial (Tizen application/tvinput APIs) |
| Roku OS | SceneGraph hub channel | **No** (Roku reserves Home) | **No** (router-level DNS only) | Partial (ECP launch for channels/inputs; user must allow) |

**Design rule:** never claim a platform does what its OS forbids. On locked-down platforms vanillaOS ships as a *hub/launcher-style app* with the vanillaOS visual language, not as a system skin.

## Product goal

One vanillaOS identity across TVs:
- same 9 visual styles and theme tokens (`platforms/shared/themes.json`)
- same information architecture: hero/top shelf, app dock, style picker, quick actions, ambient/clock feel
- same remote mental model (D-pad, OK, Back, Options/Style)
- platform-native implementation where required for performance and store/sideload reality

## What already exists (picked up)

- `app/` — production Fire TV Android/Java shell (v1.5 codebase).
- `platforms/shared/themes.json` — canonical 9-style token source.
- `platforms/shared/web-shell/` — 1080p remote-first HTML/CSS/JS shell (9 styles, dock, sidebar, style modal, localStorage persistence, platform bridge interface). Works as a desktop preview and as the runtime base for webOS/Tizen.
- `platforms/lg-webos/` — webOS wrapper (`appinfo.json`, `webos-bridge.js`, build script) that injects Luna launch/list bridge.
- `platforms/samsung-tizen/` — Tizen wrapper (`config.xml`, `tizen-bridge.js`, build script) with key registration + `tizen.application` launch/list.
- `platforms/roku-os/` — native SceneGraph starter (`MainScene` + `ThemeConfig`) with 9 styles, focus dock, `*` style cycling, registry persistence, ECP channel launch.
- `platforms/apple-tv/` — SwiftUI starter (ThemeStore/HomeView/CompassplateView) with 9 styles, card focus UI, URL-scheme launching.
- `platforms/android-tv-google-tv/` — Android TV / Google TV install scripts (ABI-aware APK selection/repack, ADB permissions, launcher takeover/restore, Private DNS).
- `platforms/ARCHITECTURE.md` — capability matrix and roadmap.

## Design by platform

### 1. Fire TV (source of truth, production)
- Keep `app/` as the reference implementation.
- Continue shipping: launcher replacement, accessibility key routing, native settings/inputs panels, offline Vosk voice, ambient screensaver, hardening/adblock scripts.
- Extract/keep theme names and semantics aligned with `platforms/shared/themes.json`.

### 2. Google TV / Android TV (native Android port)
- Reuse the existing Android app (`app/`) and installer path in `platforms/android-tv-google-tv/`.
- **Done/started:** ABI detection, universal repack for 64-bit-only devices, Private DNS (Control D/AdGuard/Mullvad), launcher set/takeover/restore.
- **Next:**
  - Bundle `arm64-v8a` Vosk/JNA natives (or split APKs) so voice works on 64-bit-only Google TV devices without stripping libs.
  - Replace Fire-TV-only assumptions in UI copy and settings (detect Fire OS vs Google TV; hide/rename "Fire TV menu/settings" where inappropriate).
  - Add TV input handling via `TvInputManager` where available; gracefully no-op on streaming boxes without inputs.
  - Validate HOME-role behavior on Google TV (Android 11+) and provide a fallback "set default launcher" flow.

### 3. Apple TV (tvOS native SwiftUI)
- **App model:** tvOS app (SwiftUI). Not a Home replacement.
- **UX:** Top Shelf hero + horizontal app dock + style picker sheet; focus/parallax via native tvOS focus engine.
- **Data:** map `ThemeStore` to `platforms/shared/themes.json` tokens (keep in sync; future: generate Swift theme constants from JSON).
- **App launching:** URL schemes for known apps; show "not installed" toast when open fails. Maintain `LSApplicationQueriesSchemes`.
- **compassplate:** tvOS has no public `WKWebView`. v2 design uses native catalog + `AVPlayer` stream handoff / deep link; long-term option is a companion iOS/iPadOS remote that hands off playback.
- **Ad blocking:** document DNS profile install (Control D/AdGuard/Mullvad) — not controlled by the app.
- **Next:**
  - Add real app icon assets and Top Shelf extension.
  - Add Siri Remote gesture polish and settings screen (DNS instructions, style preview).
  - Generate/share theme tokens from `themes.json`.

### 4. LG webOS (web app)
- **App model:** webOS packaged web app (`.ipk`), Luna bridge.
- **UX:** shared web-shell (9 styles) with webOS keycodes and Magic Remote back key.
- **App launching:** `luna://com.webos.applicationManager/launch` + `listLaunchPoints` for installed apps/inputs.
- **compassplate:** opens in-app/web runtime URL (webOS Chromium supports it).
- **Limitations:** no official home replacement, no system adblock, no system settings control. Position as a fast hub/homebase app; optional homebrew autostart is user-managed.
- **Next:**
  - Add real `icon.png`/`largeIcon.png` assets.
  - Map webOS input sources (HDMI) from `eim`/input services where available.
  - Add Magic Remote pointer/hover support (optional) while keeping D-pad primary.
  - Add "Open TV input / Settings" quick actions via Luna services where permitted.

### 5. Samsung Tizen (web app)
- **App model:** Tizen web app (`.wgt`).
- **UX:** shared web-shell + Tizen key registration and app launch/list bridge.
- **App launching:** `tizen.application.launch/getAppsInfo`.
- **Limitations:** no official home replacement, no system adblock. Developer Mode required for sideload.
- **Next:**
  - Add icon assets and Tizen package metadata polish.
  - Add input-source switching via `tizen.tvwindow` where supported.
  - Handle Tizen remote key names consistently across TV years.
  - Add a lightweight "pin to Home / Auto Start" instruction in-app.

### 6. Roku OS (native SceneGraph)
- **App model:** sideloaded SceneGraph channel (hub). No Home replacement.
- **UX:** 9 styles, left/right dock focus, `*`/replay cycles style, OK launches via ECP.
- **App launching:** local ECP `http://127.0.0.1:8060/launch/<id>` (requires "Control by mobile apps" permission on modern Roku OS).
- **compassplate:** deep link to a Roku web-video-capable path or open a companion/browser flow (Roku has no general browser); v2 design uses a native catalog row + "open on phone/cast" fallback when no direct playback path exists.
- **Next:**
  - Add app icons (PNG) and focus animations matching spring feel within SceneGraph limits.
  - Add channel-id discovery from ECP `query/apps` at runtime.
  - Add settings row (ECP permission check, style picker grid, about).
  - Add HDMI input tiles only when present.

## Shared design system

- **Tokens:** `platforms/shared/themes.json` is canonical (names, keys, colors, layout, sfx pack ids).
- **Layouts:** `editorial`, `tvos`, `wii`, `carousel_flat`, `carousel_3d`, `noir`, `xmb`, `retro`, `nordic`.
- **Motion:** 60fps target, no per-frame allocations, critically damped springs (see `ARCHITECTURE.md`).
- **Remote:** D-pad/OK/Back/Options map per platform; style picker accessible everywhere.
- **Branding:** vanillaOS wordmark, monochrome-first, ad-free/no tracking.

## Delivery / CI (next)

- Android: build Fire TV APK + universal/ABI-split Android TV APKs.
- webOS: `ares-package` -> `.ipk`.
- Tizen: `tizen package` -> `.wgt`.
- Roku: zip channel -> `.zip` sideload package.
- Apple TV: Xcode archive -> `.ipa` (requires Apple Developer signing/sideload workflow).

## Definition of done for "v2 multi-platform"

- Fire TV: no regressions (existing v1.5 behavior).
- Android TV/Google TV: installs and launches on 32-bit and 64-bit devices; launcher works; DNS toggle works.
- Apple TV: builds in Xcode, runs on Apple TV, switches 9 styles, launches installed apps via URL schemes.
- webOS/Tizen: packages install in developer mode, D-pad works, style persists, apps/inputs launch via platform bridge.
- Roku: zip sideloads, 9 styles persist, channels launch via ECP (with permission).
- README has accurate per-platform tutorials and honest limitation notes.
