#!/usr/bin/env bash
# 各レッスンの .sh を動かし、.out と比べる。UPDATE=1 で書き直す
cd "$(dirname "$0")"
fail=0
one() {
  echo "-- $1"
  actual=$(bash "$1" $3 2>&1)
  if [ -n "$UPDATE" ]; then printf '%s\n' "$actual" > "$2"
  else diff -u "$2" <(printf '%s\n' "$actual") || fail=1; fi
}
for f in 01/proxy 01/broken 01/apache 02/deploy 02/threads 03/which 04/balance; do one $f.sh $f.out; done
one exercise/check.sh exercise/check.out
one exercise/check.sh exercise/answer/check.out answer
exit $fail
