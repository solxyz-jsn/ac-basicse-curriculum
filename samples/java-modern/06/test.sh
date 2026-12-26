#!/usr/bin/env bash
# Pinned.java を、OS のスレッド 2 本で動かす。JDK 24 からは結果が変わるので、21〜23 のときだけ比べる
set -euo pipefail
cd "$(dirname "$0")"
major=$(java -version 2>&1 | head -1 | cut -d'"' -f2 | cut -d. -f1)
out=$(java -Djdk.virtualThreadScheduler.parallelism=2 -Djdk.virtualThreadScheduler.maxPoolSize=2 Pinned.java)
printf '%s\n' "$out"
if [ "$major" -le 23 ]; then
  printf '%s\n' "$out" | diff -u pinned.out -
fi
