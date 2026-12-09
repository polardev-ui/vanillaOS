#!/usr/bin/env bash
# vanillaOS unified macOS/Linux installer & control tool
# Usage: ./scripts/vanilla.sh [menu | find | connect [ip] | install | harden | adblock [adguard|mullvad|controld|off] | all | status | restore | shot]
set -uo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"; ST="$ROOT/state"; mkdir -p "$ST"
PKG=com.joshclark.vanillaos; SVC="$PKG/$PKG.HomeService"; APK="$ROOT/dist/vanillaOS.apk"
OTA="com.amazon.device.software.ota com.amazon.device.software.ota.override com.amazon.tv.forcedotaupdater.v2"
PRIV="com.amazon.vizzini com.amazon.alexa.externalmediaplayer.fireos com.amazon.tv.alexanotifications com.amazon.hedwig com.amazon.tcomm com.amazon.client.metrics com.amazon.client.metrics.api com.amazon.device.crashmanager com.amazon.dp.logger com.amazon.logan com.amazon.wirelessmetrics.service com.amazon.kso com.amazon.precog"

find_adb() {
  for cand in "$(command -v adb 2>/dev/null || true)" \
              "$HOME/Library/Android/sdk/platform-tools/adb" \
              "$HOME/Android/Sdk/platform-tools/adb" \
              "/opt/homebrew/bin/adb" \
              "/usr/local/bin/adb"; do
    [ -n "$cand" ] && [ -x "$cand" ] && { echo "$cand"; return 0; }
  done
  return 1
}
ADB="$(find_adb || true)"
require_adb() {
  if [ -z "$ADB" ]; then
    echo "ADB not found. Install it on macOS with: brew install android-platform-tools"
    echo "Or on Ubuntu/Debian with: sudo apt install adb"
    exit 1
  fi
}

dev() { cat "$ST/target" 2>/dev/null; }
a() { require_adb; "$ADB" -s "$(dev)" "$@"; }
s() { a shell "$@" 2>&1 | tr -d '\r'; }

find_tv() {
  local net=""
  if command -v ipconfig >/dev/null 2>&1; then
    net=$(ipconfig getifaddr en0 2>/dev/null || ipconfig getifaddr en1 2>/dev/null || true)
  elif command -v hostname >/dev/null 2>&1; then
    net=$(hostname -I 2>/dev/null | awk '{print $1}')
  fi
  [ -z "$net" ] && { echo "Could not detect local subnet. Pass your TV IP directly: ./scripts/vanilla.sh connect <TV-IP>"; return 1; }
  net=${net%.*}
  echo "Scanning $net.1-254 for ADB on port 5555..." >&2
  for i in $(seq 1 254); do
    (nc -z -G 1 "$net.$i" 5555 >/dev/null 2>&1 && echo "$net.$i") &
  done
  wait
}

connect() {
  require_adb
  ip=${1:-}
  [ -z "$ip" ] && ip=$(find_tv | head -1)
  [ -z "$ip" ] && { echo "No TV with ADB on :5555 found. Turn on ADB Debugging on your TV and pass its IP."; exit 1; }
  echo "$ip:5555" > "$ST/target"
  "$ADB" connect "$ip:5555"
  sleep 2
  "$ADB" -s "$ip:5555" get-state 2>&1
}

svc_on() {
  cur=$(s settings get secure enabled_accessibility_services)
  case "$cur" in *"$SVC"*) new="$cur";; ""|null) new="$SVC";; *) new="$cur:$SVC";; esac
  s settings put secure enabled_accessibility_services "$new"
  s settings put secure accessibility_enabled 1
}

install() {
  require_adb
  [ -f "$APK" ] || "$ROOT/scripts/build.sh"
  a install -r "$APK" || exit 1
  s pm grant $PKG android.permission.WRITE_SECURE_SETTINGS
  s appops set $PKG SYSTEM_ALERT_WINDOW allow
  s appops set $PKG GET_USAGE_STATS allow
  s appops set $PKG WRITE_SETTINGS allow
  s pm grant $PKG android.permission.RECORD_AUDIO
  s pm grant $PKG android.permission.READ_EXTERNAL_STORAGE
  s pm grant $PKG android.permission.READ_LOGS
  s am force-stop $PKG
  s pm grant $PKG android.permission.ACCESS_FINE_LOCATION
  s pm grant $PKG android.permission.ACCESS_COARSE_LOCATION
  svc_on
  s am start -n $PKG/.MainActivity >/dev/null
  sleep 2
  MD="$ROOT/vendor/model/vosk-model-small-en-us-0.15"; DEST=/sdcard/vanillaOS/vosk-model
  if [ -d "$MD" ] && ! s ls "$DEST/am/final.mdl" >/dev/null 2>&1; then
    s mkdir -p "$DEST"
    a push "$MD/." "$DEST/" >/dev/null && echo "On-device voice model installed."
  fi
  echo "vanillaOS installed, Home takeover enabled."
}

off() {
  p=$1
  grep -qx "package:$p" "$ST/pk.txt" || { echo "  -    $p (not on this TV)"; return; }
  o=$(s pm disable-user --user 0 "$p")
  if echo "$o" | grep -q "disabled"; then echo "  OFF  $p"; echo "disable $p" >> "$ST/changes.txt"; return; fi
  o2=$(s pm uninstall -k --user 0 "$p")
  if echo "$o2" | grep -q Success; then echo "  OFF  $p (removed for user, restorable)"; echo "uninstall $p" >> "$ST/changes.txt"; else echo "  FAIL $p: $o"; fi
}

harden() {
  s pm list packages > "$ST/pk.txt"
  echo "Updates:"; for p in $OTA; do off "$p"; done
  echo "Alexa / telemetry / ads:"; for p in $PRIV; do off "$p"; done
  s settings put secure limit_ad_tracking 1
  echo "Interest-based ad tracking: limited"
}

adblock() {
  case "${1:-adguard}" in
    off) s settings put global private_dns_mode off; echo "Ad blocker off"; return;;
    adguard) h=dns.adguard-dns.com;;
    mullvad) h=adblock.dns.mullvad.net;;
    controld|oisd) h=x-oisd.freedns.controld.com;;
    *) h=$1;;
  esac
  s settings put global private_dns_specifier "$h"
  s settings put global private_dns_mode hostname
  echo "System-wide ad blocking via $h"
}

status() {
  echo "device: $(dev) $(s getprop ro.product.model) / $(s getprop ro.build.version.name)"
  echo "service: $(s settings get secure enabled_accessibility_services)"
  echo "dns: $(s settings get global private_dns_mode) $(s settings get global private_dns_specifier)"
  for p in $OTA $PRIV; do st=$(s pm list packages -d | grep -c "package:$p$"); [ "$st" = 1 ] && echo "  disabled $p"; done
}

restore() {
  [ -f "$ST/changes.txt" ] && sort -u "$ST/changes.txt" | while read -r m p; do
    if [ "$m" = disable ]; then s pm enable "$p"; else s cmd package install-existing "$p"; fi
  done
  mv "$ST/changes.txt" "$ST/changes.restored.$(date +%s)" 2>/dev/null || true
  adblock off
  cur=$(s settings get secure enabled_accessibility_services)
  s settings put secure enabled_accessibility_services "$(echo "$cur" | sed "s#:*$SVC##")"
  echo "Restored. Remove the app too with: $ADB uninstall $PKG"
}

menu() {
  require_adb
  while true; do
    echo ""
    echo "=========================================="
    echo "   vanillaOS — macOS / Linux Installer"
    echo "=========================================="
    [ -f "$ST/target" ] && echo "  Connected TV: $(dev)" || echo "  Connected TV: (none yet)"
    echo ""
    echo "  1) Auto-scan & connect to TV"
    echo "  2) Connect by IP address"
    echo "  3) Install vanillaOS (update / install app + permissions)"
    echo "  4) Full setup (install + harden Fire TV + AdGuard DNS)"
    echo "  5) Set Ad Blocker (AdGuard / Control D / Mullvad / Off)"
    echo "  6) Check TV status"
    echo "  7) Restore stock Fire TV"
    echo "  8) Quit"
    echo ""
    read -r -p "Choose [1-8]: " ch
    case "$ch" in
      1) connect ;;
      2) read -r -p "Enter TV IP (e.g. 192.168.1.225): " ip; connect "$ip" ;;
      3) install ;;
      4) install; harden; adblock adguard ;;
      5) read -r -p "Provider [adguard / controld / mullvad / off]: " p; adblock "${p:-adguard}" ;;
      6) status ;;
      7) restore ;;
      8|q|Q) exit 0 ;;
      *) echo "Invalid option." ;;
    esac
  done
}

case "${1:-help}" in
  menu) menu;;
  find) find_tv;;
  connect) connect "${2:-}";;
  install) install;;
  harden) harden;;
  adblock) adblock "${2:-adguard}";;
  all) install; harden; adblock adguard;;
  status) status;;
  restore) restore;;
  shot) a exec-out screencap -p > "${2:-$ROOT/state/screen.png}" && echo "saved ${2:-$ROOT/state/screen.png}";;
  *) sed -n 3p "$0";;
esac
