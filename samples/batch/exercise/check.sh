#!/usr/bin/env bash
# 引数を変えて 2 回動かし、件数と合計が変わらないことを見る
cd "$(dirname "$0")"
. ../lib.sh
[ -n "$ANSWER_APP" ] && APP=$ANSWER_APP
reset
docker exec -i db-lab psql -X -q -U app -d lab < schema.sql
job job=payments date=2026-12-08 file=payments-1208.csv
first=$?
job job=payments date=2026-12-08 file=payments-1208.csv run=2
sql "SELECT count(*), sum(amount) FROM payments"
[ $first = 4 ]
