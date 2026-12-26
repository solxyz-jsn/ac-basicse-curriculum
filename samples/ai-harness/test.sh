#!/usr/bin/env bash
# 01 から 03 を動かし、.out と比べる。UPDATE=1 で書き直す
cd "$(dirname "$0")"
fail=0
one() {
  echo "-- $1"
  actual=$(cd "$(dirname "$1")" && node "$(basename "$1")" "${@:2}" 2>&1)
  if [ -n "$UPDATE" ]; then printf '%s\n' "$actual" > "${1%.mjs}.out"; else diff -u "${1%.mjs}.out" <(printf '%s\n' "$actual") || fail=1; fi
}
one 01/lint.mjs AGENTS-old.md AGENTS.md
one 02/gate.mjs
(cd 03 && npm ci --no-audit --no-fund > /dev/null) || exit 1
one 03/host.mjs
exit $fail
