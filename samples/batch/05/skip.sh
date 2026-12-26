#!/usr/bin/env bash
# 悪い行だけを飛ばし、残りを取り込む
cd "$(dirname "$0")"
. ../lib.sh
reset

job job=importSkip date=2026-12-08 file=../02/orders-bad.csv
sql "SELECT count(*), sum(amount) FROM orders"
