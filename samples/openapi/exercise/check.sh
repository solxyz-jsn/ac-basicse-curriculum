#!/usr/bin/env bash
f=$1; [ -f "$f" ] || { echo "仕様書を指定する: bash check.sh stock.yaml"; exit 1; }
node "$(dirname "$0")/check.mjs" "$f"
