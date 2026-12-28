#!/usr/bin/env bash
# 01 の JMeter と Gatling を動かし、.out と比べる(02 と 03 は Main.java)。UPDATE=1 で書き直す
cd "$(dirname "$0")"
fail=0
one() {
  echo "-- $1"; actual=$(bash "$1" 2> /dev/null)
  if [ -n "$UPDATE" ]; then printf '%s\n' "$actual" > "${1%.sh}.out"
  else diff -u "${1%.sh}.out" <(printf '%s\n' "$actual") || fail=1; fi
}
one 01/run.sh           # 2 つとも同じ番号のポートを使うので、順に動かす
one 01/gatling/run.sh
exit $fail
