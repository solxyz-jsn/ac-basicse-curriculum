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
one 02/run.out bash 02/run.sh
one 02/equals.out java -Dstdout.encoding=UTF-8 02/EqualsDemo.java
one 04/release.out bash 04/release.sh
one exercise/check.out node exercise/check.mjs exercise/ci.yml
one exercise/answer/check.out node exercise/check.mjs exercise/answer/ci.yml
exit $fail
