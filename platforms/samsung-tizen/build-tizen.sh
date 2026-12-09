#!/usr/bin/env bash
# Bundles platforms/shared/web-shell + Samsung Tizen bridge and builds a .wgt via tizen CLI
set -euo pipefail
DIR="$(cd "$(dirname "$0")" && pwd)"
SHARED="$DIR/../shared/web-shell"
STAGE="$DIR/build"
DIST="$DIR/dist"

rm -rf "$STAGE" && mkdir -p "$STAGE" "$DIST"
cp "$SHARED/styles.css" "$SHARED/app.js" "$DIR/config.xml" "$DIR/tizen-bridge.js" "$STAGE/"
sed 's|<script src="app.js"></script>|<script src="$WEBAPIS/webapis/webapis.js"></script>\n  <script src="tizen-bridge.js"></script>\n  <script src="app.js"></script>|' \
  "$SHARED/index.html" > "$STAGE/index.html"

if command -v tizen >/dev/null 2>&1; then
  tizen package -t wgt -o "$DIST" -- "$STAGE"
  echo "Built Samsung Tizen .wgt in $DIST"
else
  echo "Staged Samsung Tizen project in $STAGE."
  echo "Open $STAGE in Tizen Studio or run: tizen package -t wgt -o $DIST -- $STAGE"
fi
