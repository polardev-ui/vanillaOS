# vanillaOS for Samsung Tizen TV

A native **Samsung Tizen TV** `.wgt` application built on the shared **vanillaOS Web Shell** (`platforms/shared/web-shell/`) with Samsung `tizen.application` and `tizen.tvinputdevice` APIs.

## Capabilities on Samsung Tizen
- **All 9 vanillaOS visual themes** running smoothly on Tizen's Chromium engine at 1080p/4K.
- **Native Samsung Remote Key Registration** (`ColorF0Red`, `ColorF1Green`, `Tools`, `Return` key `10009`).
- **Native App Launching** via `tizen.application.launch(appId)` + installed app discovery (`tizen.application.getAppsInfo()`).
- **Built-in `compassplate` Launch** directly inside the TV runtime.

## Build & Sideload (Samsung Developer Mode)

1. On your Samsung TV, open **Apps**, press **`1 2 3 4 5`** on the remote to open **Developer Mode**, toggle it **ON**, and enter your PC/Mac's IP address. Reboot the TV.
2. Install **Tizen Studio** (with TV Extensions) and create a Samsung Author & Distributor certificate.
3. Connect to your TV via `sdb connect <TV-IP>:26101`.
4. Stage & package the `.wgt`:
   ```bash
   ./platforms/samsung-tizen/build-tizen.sh
   tizen install -n vanillaOS.wgt -t <TV-DEVICE-NAME> -- platforms/samsung-tizen/dist
   ```
