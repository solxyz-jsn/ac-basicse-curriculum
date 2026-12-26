#!/usr/bin/env bash
# 01(Kafka と RabbitMQ)と 03 の SQL を動かし、.out と比べる。UPDATE=1 で書き直す。KEEP=1 で、コンテナを残す
cd "$(dirname "$0")"
fail=0
compare() {
  if [ -n "$UPDATE" ]; then printf '%s\n' "$2" > "$1"; else diff -u "$1" <(printf '%s\n' "$2") || fail=1; fi
}
for f in 01/kafka.sh 01/rabbit.sh; do
  echo "-- $f"; compare "${f%.sh}.out" "$(cd 01 && bash "$(basename "$f")" 2>&1)"
done
echo "-- 03/dedupe.sql"
running=$(docker ps -q -f 'name=^db-lab$')
compare 03/dedupe.out "$(bash ../db-lab/run.sh 03/dedupe.sql)"
[ -n "$running" ] || bash ../db-lab/run.sh stop > /dev/null
[ -n "$KEEP" ] || bash lib.sh stop > /dev/null
exit $fail
