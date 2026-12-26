#!/usr/bin/env bash
# 01 から 03 を動かし、.out と比べる。UPDATE=1 で書き直す。KEEP=1 で、コンテナを残す
cd "$(dirname "$0")"
fail=0
compare() {
  if [ -n "$UPDATE" ]; then printf '%s\n' "$2" > "$1"; else diff -u "$1" <(printf '%s\n' "$2") || fail=1; fi
}
for f in 01/session.sh 01/evict.sh 01/cache.sh 02/search.sh 02/synonym.sh; do
  echo "-- $f"
  compare "${f%.sh}.out" "$(cd "$(dirname "$f")" && bash "$(basename "$f")" 2> /dev/null)"
done
echo "-- 03/trigram.sql"
running=$(docker ps -q -f 'name=^db-lab$')
# 計画を立てるときに読んだブロックの数は、毎回変わるので比べない
compare 03/trigram.out "$(bash ../db-lab/run.sh 03/trigram.sql | awk '/^ Planning:/ { skip = 2 } skip > 0 { skip--; next } !/^\([0-9]+ rows\)/')"
[ -n "$running" ] || bash ../db-lab/run.sh stop > /dev/null
[ -n "$KEEP" ] || bash lib.sh stop > /dev/null
exit $fail
