#!/usr/bin/env bash
# 各レッスンの .sh を動かし、.out と比べる。UPDATE=1 で書き直す
cd "$(dirname "$0")"
fail=0
one() {
  local out=$1; shift
  echo "-- $*"
  actual=$("$@" 2>&1)
  if [ -n "$UPDATE" ]; then printf '%s\n' "$actual" > "$out"
  else diff -u "$out" <(printf '%s\n' "$actual") || fail=1; fi
}
one 01/run.out bash 01/run.sh
one 03/format.out bash 03/format.sh
one 03/blame.out bash 03/blame.sh
one 04/run.out bash 04/run.sh
one exercise/check.out bash exercise/check.sh
one exercise/answer/check.out bash exercise/check.sh answer
exit $fail
