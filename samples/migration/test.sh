#!/usr/bin/env bash
# 01 の SQL を動かし、.out と比べる(02 から 04 は Main.java)。UPDATE=1 で書き直す
cd "$(dirname "$0")"
running=$(docker ps -q -f 'name=^db-lab$'); fail=0
for f in 01/profile.sql 01/migrate.sql; do
  echo "-- $f"; actual=$(bash run.sh "$f")
  if [ -n "$UPDATE" ]; then printf '%s\n' "$actual" > "${f%.sql}.out"
  else diff -u "${f%.sql}.out" <(printf '%s\n' "$actual") || fail=1; fi
done
[ -n "$running" ] || [ -n "$KEEP" ] || bash ../db-lab/run.sh stop > /dev/null
exit $fail
