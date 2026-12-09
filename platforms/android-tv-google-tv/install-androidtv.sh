#!/usr/bin/env bash
# vanillaOS installer for Google TV & Android TV (macOS / Linux)
# Usage: ./platforms/android-tv-google-tv/install-androidtv.sh [connect <ip> | install | takeover | adblock [controld|adguard|mullvad|off] | restore]
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
ST="$ROOT/state"; mkdir -p "$ST"
PKG="com.joshclark.vanillaos"
SVC="$PKG/$PKG.HomeService"
APK="$ROOT/dist/vanillaOS.apk"
GTV_LAUNCHERS="com.google.android.apps.tv.launcherx com.google.android.tungsten.setupwraith com.google.android.tvlauncher"

ADB="$(command -v adb 2>/dev/null || echo "$HOME/Library/Android/sdk/platform-tools/adb")"
[ -x "$ADB" ] || { echo "ADB not found. Install via: brew install android-platform-tools"; exit 1; }

dev() { cat "$ST/androidtv_target" 2>/dev/null || true; }
a() { local d; d="$(dev)"; [ -n "$d" ] && "$ADB" -s "$d" "$@" || "$ADB" "$@"; }
s() { a shell "$@" 2>&1 | tr -d '\r'; }

connect_tv() {
  local ip="${1:-}"
  [ -z "$ip" ] && { echo "Usage: $0 connect <TV-IP[:port]>"; exit 1; }
  [[ "$ip" == *:* ]] || ip="$ip:5555"
  echo "$ip" > "$ST/androidtv_target"
  "$ADB" connect "$ip"
  sleep 1
  "$ADB" -s "$ip" get-state
}

prepare_apk() {
  [ -f "$APK" ] || "$ROOT/scripts/build.sh"
  local abis; abis="$(s getprop ro.product.cpu.abilist)"
  echo "Detected TV ABIs: $abis"
  if echo "$abis" | grep -q "armeabi-v7a"; then
    echo "$APK"
    return 0
  fi
  # 64-bit-only Android TV / Google TV: strip 32-bit Vosk .so and re-sign into a universal APK
  local SDK="${ANDROID_HOME:-$HOME/Library/Android/sdk}"
  local BT; BT="$(ls -d "$SDK"/build-tools/* 2>/dev/null | sort -V | tail -n1 || true)"
  if [ -z "$BT" ]; then
    echo "TV is 64-bit only ($abis) and Android build-tools were not found to repackage universal APK." >&2
    echo "Install Android build-tools or run on a 32/64-bit TV." >&2
    exit 1
  fi
  local UNI_RAW="$ROOT/build/vanillaOS-androidtv-raw.apk"
  local UNI="$ROOT/dist/vanillaOS-androidtv.apk"
  mkdir -p "$ROOT/build"
  cp "$APK" "$UNI_RAW"
  zip -q -d "$UNI_RAW" "lib/armeabi-v7a/*" "META-INF/*" || true
  "$BT/zipalign" -f 4 "$UNI_RAW" "$UNI"
  "$BT/apksigner" sign --ks "$ROOT/keystore/vanilla.jks" --ks-pass pass:vanillaos --key-pass pass:vanillaos --out "$UNI" "$UNI"
  echo "$UNI"
}

install_tv() {
  local target_apk; target_apk="$(prepare_apk | tail -n1)"
  echo "Installing $target_apk ..."
  a install -r "$target_apk"
  s pm grant "$PKG" android.permission.WRITE_SECURE_SETTINGS || true
  s appops set "$PKG" SYSTEM_ALERT_WINDOW allow || true
  s appops set "$PKG" GET_USAGE_STATS allow || true
  s appops set "$PKG" WRITE_SETTINGS allow || true
  s pm grant "$PKG" android.permission.RECORD_AUDIO || true
  local cur; cur="$(s settings get secure enabled_accessibility_services)"
  case "$cur" in *"$SVC"*) ;; ""|null) cur="$SVC";; *) cur="$cur:$SVC";; esac
  s settings put secure enabled_accessibility_services "$cur" || true
  s settings put secure accessibility_enabled 1 || true
  s cmd package set-home-activity "$PKG/.MainActivity" >/dev/null 2>&1 || true
  s am start -n "$PKG/.MainActivity" >/dev/null
  echo "vanillaOS installed on Google TV / Android TV!"
}

takeover_tv() {
  for p in $GTV_LAUNCHERS; do
    if s pm list packages | grep -qx "package:$p"; then
      s pm disable-user --user 0 "$p" && echo "Disabled stock launcher: $p"
      echo "$p" >> "$ST/androidtv_disabled.txt"
    fi
  done
  s cmd package set-home-activity "$PKG/.MainActivity" >/dev/null 2>&1 || true
  s am start -n "$PKG/.MainActivity" >/dev/null
}

adblock_tv() {
  local h
  case "${1:-controld}" in
    off) s settings put global private_dns_mode off; echo "Private DNS off"; return;;
    adguard) h="dns.adguard-dns.com";;
    mullvad) h="adblock.dns.mullvad.net";;
    controld|oisd) h="x-oisd.freedns.controld.com";;
    *) h="$1";;
  esac
  s settings put global private_dns_specifier "$h"
  s settings put global private_dns_mode hostname
  echo "Private DNS set to $h"
}

restore_tv() {
  if [ -f "$ST/androidtv_disabled.txt" ]; then
    sort -u "$ST/androidtv_disabled.txt" | while read -r p; do
      [ -n "$p" ] && s pm enable "$p" && echo "Re-enabled: $p"
    done
    rm -f "$ST/androidtv_disabled.txt"
  fi
  s settings put global private_dns_mode off || true
  local cur; cur="$(s settings get secure enabled_accessibility_services)"
  s settings put secure enabled_accessibility_services "$(echo "$cur" | sed "s#:*$SVC##")" || true
  echo "Stock Google TV / Android TV launcher restored."
}

case "${1:-help}" in
  connect) connect_tv "${2:-}" ;;
  install) install_tv ;;
  takeover) takeover_tv ;;
  adblock) adblock_tv "${2:-controld}" ;;
  restore) restore_tv ;;
  *) echo "Usage: $0 [connect <ip> | install | takeover | adblock [controld|adguard|mullvad|off] | restore]" ;;
esac
