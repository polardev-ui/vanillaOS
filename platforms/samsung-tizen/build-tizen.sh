#!/usr/bin/env bash
# Builds the Samsung Tizen .wgt: a canvas port of the Fire TV UI (see app/ and tools/j2js.py).
#   1. regenerates app/js/gen from the Android Java sources
#   2. stages app/ + config.xml and packages it with the tizen CLI (active certificate profile)
set -euo pipefail
DIR="$(cd "$(dirname "$0")" && pwd)"
STAGE="$DIR/build"
DIST="$DIR/dist"

python3 "$DIR/tools/j2js.py"
rm -rf "$STAGE" && mkdir -p "$STAGE" "$DIST"
cp -R "$DIR/app/." "$STAGE/"
rm -f "$STAGE/js/overrides.js"
cp "$DIR/config.xml" "$STAGE/"
# Samsung's webapis.js is served by the TV itself
sed -i '' 's|<!--TIZEN_WEBAPIS-->|<script src="$WEBAPIS/webapis/webapis.js"></script>|' "$STAGE/index.html"

if command -v tizen >/dev/null 2>&1; then
  rm -f "$DIST"/*.wgt
  tizen package -t wgt -o "$DIST" -- "$STAGE"
  echo "Built Samsung Tizen .wgt in $DIST"
else
  echo "Staged Samsung Tizen project in $STAGE."
  echo "Open $STAGE in Tizen Studio or run: tizen package -t wgt -o $DIST -- $STAGE"
fi
