# vanillaOS for Roku OS (BrightScript / SceneGraph)

A native **Roku SceneGraph** hub channel bringing vanillaOS's **9 visual styles**, Top Shelf hero, frosted dock, and clean channel launcher to **Roku Streaming Sticks, Roku Ultra, and Roku TVs**.

## Platform Notes (Roku OS)
- **Home Button**: Roku reserves the physical Home button for the OS; vanillaOS runs as a pinned first-slot sideloaded Hub Channel.
- **Instant Style Switching**: Press **`*` (Options)** on your Roku remote at any time to cycle through all **9 vanillaOS styles** (`vanillaOS`, `Apple TV`, `Wii Menu`, `Carousel Flat`, `Carousel 3D`, `Cinema Noir`, `PS XMB`, `Retro CRT`, `Nordic Mist`), saved permanently to Roku's `roRegistrySection`.
- **Launching Installed Channels & HDMI Inputs**: Uses Roku's local ECP endpoint (`http://127.0.0.1:8060/launch/<id>`) to launch YouTube (`837`), Netflix (`12`), Prime Video (`13`), Disney+ (`291097`), Plex (`13535`), Spotify (`22297`), and HDMI inputs (`tvinput.hdmi1`). *(Enable **Settings → System → Advanced system settings → Control by mobile apps → Network access: Permissive** on Roku OS 13+ if needed.)*

## How to Build & Sideload on Roku

1. Enable **Roku Developer Mode** on your Roku remote:
   - Press **Home ×3, Up ×2, Right, Left, Right, Left, Right**
   - Enable Installer, set a developer password, and reboot.
2. Package (and optionally upload directly to your Roku):
   ```bash
   # Build dist/vanillaOS-roku.zip
   ./platforms/roku-os/build-roku.sh

   # Or build + sideload straight to your Roku IP:
   ./platforms/roku-os/build-roku.sh 192.168.1.XXX your_dev_password
   ```
