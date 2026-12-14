#!/bin/bash
# Re-render marketing screenshots (default en; LANGS="uz ru en" for more):
#   bash store/graphics/marketing/src/render.sh
set -e
CHROME="/Applications/Google Chrome.app/Contents/MacOS/Google Chrome"
SRC="$(cd "$(dirname "$0")" && pwd)"
OUT="$(dirname "$SRC")"
NAMES=(dashboard focus-timer habits tasks mahalla stats achievements palettes-dark)
LANGS=${LANGS:-en}
for lang in $LANGS; do
  mkdir -p "$OUT/$lang"
  for i in 1 2 3 4 5 6 7 8; do
    f="$OUT/$lang/0$i-${NAMES[$((i-1))]}.png"
    "$CHROME" --headless=new --disable-gpu --allow-file-access-from-files --force-device-scale-factor=1 \
      --hide-scrollbars --window-size=1080,1920 --virtual-time-budget=3000 \
      --screenshot="$f" "file://$SRC/index.html?lang=$lang&n=$i" >/dev/null 2>&1
    # strip alpha channel
    sips -s format png -s formatOptions best "$f" --out "$f" >/dev/null 2>&1 || true
  done
done
echo "done: $OUT ($LANGS)"
