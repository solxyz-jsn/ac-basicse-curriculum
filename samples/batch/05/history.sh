#!/usr/bin/env bash
# 失敗したジョブの記録を、DB から読む
cd "$(dirname "$0")"
. ../lib.sh
reset
job job=import date=2026-12-08 file=../02/orders-bad.csv
echo "\$ psql -f history.sql"
docker exec -i db-lab psql -X -q -U app -d lab < history.sql
