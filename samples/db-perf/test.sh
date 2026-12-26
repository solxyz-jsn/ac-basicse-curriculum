#!/usr/bin/env bash
# 各 .sql を動かし、.out と比べる。UPDATE=1 で .out を書き直す
cd "$(dirname "$0")"
running=$(docker ps -q -f 'name=^db-perf$')
fail=0
for f in 0*/*.sql exercise/*.sql; do
  out=${f%.sql}.out
  echo "-- $f"
  actual=$(bash run.sh "$f")
  if [ -n "$UPDATE" ]; then printf '%s\n' "$actual" > "$out"
  else diff -u "$out" <(printf '%s\n' "$actual") || fail=1; fi
done
[ -n "$running" ] || bash run.sh stop > /dev/null
exit $fail
