#!/usr/bin/env bash
# 途中で失敗し、直してから、同じ引数で動かす
cd "$(dirname "$0")"
. ../lib.sh
reset
cp orders-bad.csv ../target/orders.csv

echo "# 1 回目。5 件目の金額が 0"
job job=import date=2026-12-08 file=../target/orders.csv
sql "SELECT order_no, amount FROM orders ORDER BY order_no"

echo "# 5 件目の金額を 1500 に直して、同じ引数で動かす"
sed 's/A005,C01,0/A005,C01,1500/' orders-bad.csv > ../target/orders.csv
job job=import date=2026-12-08 file=../target/orders.csv
sql "SELECT count(*), sum(amount) FROM orders"
