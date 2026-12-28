#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
ENGINE_STRINGS="$ROOT_DIR/DualSession/app/src/main/res/values/strings.xml"

if [[ ! -f "$ENGINE_STRINGS" ]]; then
  echo "Cloning engine not found. Run: git submodule update --init --recursive" >&2
  exit 1
fi

python3 - "$ENGINE_STRINGS" <<'PY'
from pathlib import Path
import sys

path = Path(sys.argv[1])
content = path.read_text(encoding="utf-8")
old = '<string name="app_name" translatable="false">TwinnDroid</string>'
new = '<string name="app_name" translatable="false">DualSession</string>'

if old in content:
    content = content.replace(old, new, 1)
elif new not in content:
    raise SystemExit("Expected upstream app_name string was not found; refusing to patch an unexpected source version.")

path.write_text(content, encoding="utf-8")
print("Applied DualSession launcher label.")
PY
