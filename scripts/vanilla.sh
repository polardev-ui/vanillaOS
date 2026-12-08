#!/usr/bin/env bash
# vanillaOS control: find | connect [ip] | install | harden | adblock [adguard|mullvad|off] | all | status | restore | shot
set -uo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"; ST="$ROOT/state"; mkdir -p "$ST"
PKG=com.joshclark.vanillaos; SVC="$PKG/$PKG.HomeService"; APK="$ROOT/dist/vanillaOS.apk"
OTA="com.amazon.device.software.ota com.amazon.device.software.ota.override com.amazon.tv.forcedotaupdater.v2"
PRIV="com.amazon.vizzini com.amazon.alexa.externalmediaplayer.fireos com.amazon.tv.alexanotifications com.amazon.hedwig com.amazon.tcomm com.amazon.client.metrics com.amazon.client.metrics.api com.amazon.device.crashmanager com.amazon.dp.logger com.amazon.logan com.amazon.wirelessmetrics.service com.amazon.kso com.amazon.precog"
dev() { cat "$ST/target" 2>/dev/null; }
a() { adb -s "$(dev)" "$@"; }
s() { a shell "$@" 2>&1 | tr -d '\r'; }
find_tv() { net=$(ipconfig getifaddr en0 || ipconfig getifaddr en1); net=${net%.*}
  for i in $(seq 1 254); do (nc -z -G 1 "$net.$i" 5555 >/dev/null 2>&1 && echo "$net.$i") & done; wait; }
connect() { ip=${1:-}; [ -z "$ip" ] && ip=$(find_tv | head -1); [ -z "$ip" ] && { echo "No device with ADB on :5555 found"; exit 1; }
  echo "$ip:5555" > "$ST/target"; adb connect "$ip:5555"; sleep 2; adb -s "$ip:5555" get-state 2>&1; }
svc_on() { cur=$(s settings get secure enabled_accessibility_services)
  case "$cur" in *"$SVC"*) new="$cur";; ""|null) new="$SVC";; *) new="$cur:$SVC";; esac
  s settings put secure enabled_accessibility_services "$new"; s settings put secure accessibility_enabled 1; }
install() { [ -f "$APK" ] || "$ROOT/scripts/build.sh"; a install -r "$APK" || exit 1
  s pm grant $PKG android.permission.WRITE_SECURE_SETTINGS; s appops set $PKG SYSTEM_ALERT_WINDOW allow; s appops set $PKG GET_USAGE_STATS allow; s appops set $PKG WRITE_SETTINGS allow; s pm grant $PKG android.permission.RECORD_AUDIO; s pm grant $PKG android.permission.READ_EXTERNAL_STORAGE; s pm grant $PKG android.permission.READ_LOGS; s am force-stop $PKG; s pm grant $PKG android.permission.ACCESS_FINE_LOCATION; s pm grant $PKG android.permission.ACCESS_COARSE_LOCATION; svc_on
  s am start -n $PKG/.MainActivity >/dev/null; sleep 2
  MD="$ROOT/vendor/model/vosk-model-small-en-us-0.15"; DEST=/sdcard/vanillaOS/vosk-model
  if [ -d "$MD" ] && ! s ls "$DEST/am/final.mdl" >/dev/null 2>&1; then s mkdir -p "$DEST"; a push "$MD/." "$DEST/" >/dev/null && echo "On-device voice model installed."; fi
  echo "vanillaOS installed, Home takeover enabled."; }
off() { p=$1; grep -qx "package:$p" "$ST/pk.txt" || { echo "  -    $p (not on this TV)"; return; }
  o=$(s pm disable-user --user 0 "$p"); if echo "$o" | grep -q "disabled"; then echo "  OFF  $p"; echo "disable $p" >> "$ST/changes.txt"; return; fi
  o2=$(s pm uninstall -k --user 0 "$p"); if echo "$o2" | grep -q Success; then echo "  OFF  $p (removed for user, restorable)"; echo "uninstall $p" >> "$ST/changes.txt"; else echo "  FAIL $p: $o"; fi; }
harden() { s pm list packages > "$ST/pk.txt"; echo "Updates:"; for p in $OTA; do off $p; done
  echo "Alexa / telemetry / ads:"; for p in $PRIV; do off $p; done
  s settings put secure limit_ad_tracking 1; echo "Interest-based ad tracking: limited"; }
adblock() { case "${1:-adguard}" in off) s settings put global private_dns_mode off; echo "Ad blocker off"; return;;
  adguard) h=dns.adguard-dns.com;; mullvad) h=adblock.dns.mullvad.net;; *) h=$1;; esac
  s settings put global private_dns_specifier "$h"; s settings put global private_dns_mode hostname; echo "System-wide ad blocking via $h"; }
status() { echo "device: $(dev) $(s getprop ro.product.model) / Fire OS $(s getprop ro.build.version.name)"
  echo "service: $(s settings get secure enabled_accessibility_services)"; echo "dns: $(s settings get global private_dns_mode) $(s settings get global private_dns_specifier)"
  for p in $OTA $PRIV; do st=$(s pm list packages -d | grep -c "package:$p$"); [ "$st" = 1 ] && echo "  disabled $p"; done; }
restore() { [ -f "$ST/changes.txt" ] && sort -u "$ST/changes.txt" | while read m p; do
    if [ "$m" = disable ]; then s pm enable "$p"; else s cmd package install-existing "$p"; fi; done
  mv "$ST/changes.txt" "$ST/changes.restored.$(date +%s)" 2>/dev/null; adblock off
  cur=$(s settings get secure enabled_accessibility_services); s settings put secure enabled_accessibility_services "$(echo "$cur" | sed "s#:*$SVC##")"
  echo "Restored. Remove the app too with: adb uninstall $PKG"; }
case "${1:-help}" in
  find) find_tv;; connect) connect "${2:-}";; install) install;; harden) harden;; adblock) adblock "${2:-adguard}";;
  all) install; harden; adblock adguard;; status) status;; restore) restore;;
  shot) a exec-out screencap -p > "${2:-$ROOT/state/screen.png}" && echo "saved ${2:-$ROOT/state/screen.png}";;
  *) sed -n 2p "$0";;
esac
