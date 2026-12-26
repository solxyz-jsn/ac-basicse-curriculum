#!/usr/bin/env bash
# 引数を変えて、2 回動かす。足す形と、作り直す形
cd "$(dirname "$0")"
. ../lib.sh
reset
job job=import date=2026-12-08 file=../01/orders-1208.csv > /dev/null

echo "# 足す形を、2 回"
job job=addBalance date=2026-12-08 run=1
job job=addBalance date=2026-12-08 run=2
sql "SELECT * FROM balances ORDER BY customer"

echo "# 作り直す形を、2 回"
job job=replaceDaily date=2026-12-08 run=1
job job=replaceDaily date=2026-12-08 run=2
sql "SELECT customer, amount FROM daily_sales ORDER BY customer"
