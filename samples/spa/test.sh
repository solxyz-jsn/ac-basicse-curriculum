#!/usr/bin/env bash
# 画面をビルドし、各レッスンの操作を動かして、.out と比べる。UPDATE=1 で書き直す
cd "$(dirname "$0")"
../../node_modules/.bin/vite build . --logLevel error || exit 1
fail=0
one() {
  local out=$1; shift
  echo "-- $*"
  actual=$("$@" 2>&1)
  if [ -n "$UPDATE" ]; then printf '%s\n' "$actual" > "$out"
  else diff -u "$out" <(printf '%s\n' "$actual") || fail=1; fi
}
for n in 01 02 03 04; do one $n/check.out node $n/check.mjs; done
one 05/build.out bash 05/build.sh
one exercise/before.out bash exercise/check.sh start
one exercise/answer/check.out bash exercise/check.sh answer
exit $fail
