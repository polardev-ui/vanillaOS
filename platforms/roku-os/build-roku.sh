#!/usr/bin/env bash
# Packages platforms/roku-os into dist/vanillaOS-roku.zip and optionally sideloads via Roku Dev Installer
# Usage: ./platforms/roku-os/build-roku.sh [ROKU_IP] [DEV_PASSWORD]
set -euo pipefail
DIR="$(cd "$(dirname "$0")" && pwd)"
DIST="$DIR/dist"; mkdir -p "$DIST"
ZIP="$DIST/vanillaOS-roku.zip"

rm -f "$ZIP"
(cd "$DIR" && zip -q -r "$ZIP" manifest source components)
echo "Built Roku channel package: $ZIP"

if [ -n "${1:-}" ] && [ -n "${2:-}" ]; then
  ROKU_IP="$1"
  DEV_PASS="$2"
  echo "Uploading to Roku Developer Installer at http://$ROKU_IP ..."
  curl -sS --user "rokudev:$DEV_PASS" --digest \
    -F "mysubmit=Install" \
    -F "archive=@$ZIP" \
    "http://$ROKU_IP/plugin_install" | grep -E "Install Success|Identical to previous|Failed" || echo "Upload sent (check your Roku TV screen)."
fi
