# vanillaOS for LG webOS TV

A native **LG webOS** TV application powered by the shared **vanillaOS Web Shell** (`platforms/shared/web-shell/`) and the **webOS Luna Service Bus** (`luna://com.webos.applicationManager`).

## Capabilities on LG webOS
- **All 9 vanillaOS visual themes** (Apple TV, 60fps Wii Menu, Carousel Flat/3D, Cinema Noir, PS XMB, Retro CRT, Nordic Mist, vanillaOS) rendered at 1080p/4K GPU-composited 60fps.
- **Native LG TV App & HDMI Launching** via `luna://com.webos.applicationManager/launch` (YouTube, Netflix, Disney+, Prime Video, Plex, HDMI 1–4).
- **Magic Remote & Standard IR Remote Support** (including webOS Back keycode `461`).
- **Built-in `compassplate` Launch** directly inside the Chromium-based webOS runtime.
- **Optional Quick-Launch / Autostart**: Pin to LG Quick Access (hold `0` on the Magic Remote) or configure autostart via webOS Homebrew Channel.

## Build & Sideload (LG Developer Mode)

1. Install **Developer Mode** from the LG Content Store on your LG TV and sign in.
2. Turn on **Dev Mode Status** and **Key Server** on the TV.
3. Install the official CLI (`npm install -g @webos-tools/cli`) or **webOS Dev Manager** (GUI).
4. Pair your TV once: `ares-setup-device` (name it `lgtv`).
5. Build & install vanillaOS:
   ```bash
   ./platforms/lg-webos/build-webos.sh
   ares-install -d lgtv platforms/lg-webos/dist/com.joshclark.vanillaos_2.0.0_all.ipk
   ares-launch -d lgtv com.joshclark.vanillaos
   ```
