#!/usr/bin/env bash
# Bundles platforms/shared/web-shell + webOS Luna bridge and builds a .ipk via ares-package
set -euo pipefail
DIR="$(cd "$(dirname "$0")" && pwd)"
SHARED="$DIR/../shared/web-shell"
STAGE="$DIR/build"
DIST="$DIR/dist"

rm -rf "$STAGE" && mkdir -p "$STAGE" "$DIST"
cp "$SHARED/styles.css" "$SHARED/app.js" "$DIR/appinfo.json" "$DIR/webos-bridge.js" "$STAGE/"
# Inject webos-bridge.js right before app.js in index.html
sed 's|<script src="app.js"></script>|<script src="webos-bridge.js"></script>\n  <script src="app.js"></script>|' \
  "$SHARED/index.html" > "$STAGE/index.html"

if command -v ares-package >/dev/null 2>&1; then
  ares-package --no-minify "$STAGE" -o "$DIST"
  echo "Built LG webOS package in $DIST"
else
  echo "Staged webOS app in $STAGE."
  echo "Install @webos-tools/cli (npm i -g @webos-tools/cli) and run: ares-package $STAGE -o $DIST"
fi
