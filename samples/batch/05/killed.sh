#!/usr/bin/env bash
# 途中でプロセスが落ちた後、そのまま動かし直す
cd "$(dirname "$0")"
. ../lib.sh
reset

echo "# 動いている途中で、プロセスを落とす(電源が切れたのと同じ)"
java -Dstdout.encoding=UTF-8 -jar "$APP" job=import date=2026-12-08 file=../01/orders-1208.csv slow=1000 > ../target/killed.log 2>&1 &
pid=$!
disown
until grep -q '件を書いた' ../target/killed.log; do sleep 0.2; done
kill -9 $pid
cat ../target/killed.log
echo
sql "SELECT count(*) FROM orders"
sql "SELECT job_execution_id AS id, status, exit_code, end_time FROM batch_job_execution ORDER BY 1"

echo "# そのまま動かし直す"
job job=import date=2026-12-08 file=../01/orders-1208.csv slow=1000

echo "# 動いていないことを確かめてから、記録を直し、動かし直す"
job job=recover name=import
job job=import date=2026-12-08 file=../01/orders-1208.csv slow=1000
sql "SELECT count(*) FROM orders"
