#!/usr/bin/env bash
# 各レッスンの .sh を動かし、.out と比べる。UPDATE=1 で書き直す
cd "$(dirname "$0")"
. ./lib.sh
fail=0
one() {
  local out=$1; shift
  echo "-- $*"
  actual=$("$@" 2>&1)
  if [ -n "$UPDATE" ]; then printf '%s\n' "$actual" > "$out"
  else diff -u "$out" <(printf '%s\n' "$actual") || fail=1; fi
}
for n in 02 03 04; do one $n/run.out bash $n/run.sh; done
one exercise/before.out bash exercise/check.sh
one exercise/answer/check.out bash exercise/check.sh answer
exit $fail
