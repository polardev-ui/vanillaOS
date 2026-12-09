# vanillaOS for Apple TV (tvOS 17+)

A native **SwiftUI** starter bringing vanillaOS's **9 signature themes**, floating sidebar, Top Shelf hero, and clean ad-free app hub to **Apple TV HD & Apple TV 4K**.

## Platform Notes (tvOS Sandbox)

Apple tvOS enforces strict app sandboxing:
- **Home Button**: tvOS reserves the TV/Home button for SpringBoard; vanillaOS runs as a pinned Top-Row Hub App.
- **Launching Apps**: Apps open via standard tvOS URL schemes (`youtube://`, `nflx://`, `disneyplus://`, `aiv://`, `plex://`, `infuse://`, `twitch://`, `spotify://`) registered in `LSApplicationQueriesSchemes`.
- **Ad Blocking (Control D / AdGuard / Mullvad)**: tvOS natively supports encrypted **DNS-over-HTTPS / DNS-over-TLS Configuration Profiles (`.mobileconfig`)** installed via **Apple Configurator 2** or **Settings → General → Privacy → Share Apple TV Analytics → Add Profile**.
- **`compassplate` on Apple TV**: Because tvOS does not ship public `WKWebView`, `compassplate` integrates cleanly via a native SwiftUI catalog + `AVPlayer` stream handoff (see `HomeView.swift` & `ARCHITECTURE.md`).

## How to Build & Sideload on Apple TV

1. Open **Xcode 15+** on macOS → **File → New → Project → tvOS → App** named `vanillaOS`.
2. Replace the generated Swift files with the files in `platforms/apple-tv/Sources/`.
3. Add `LSApplicationQueriesSchemes` to `Info.plist`:
   `youtube`, `nflx`, `disneyplus`, `aiv`, `plex`, `infuse`, `spotify`, `twitch`
4. Pair your Apple TV wirelessly in **Xcode → Window → Devices and Simulators** (Settings → Remotes and Devices → Remote App and Devices on Apple TV).
5. Select your Apple TV as the run destination and press **⌘R** (or archive an `.ipa` to sideload via **Sideloadly**).
