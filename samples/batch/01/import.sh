#!/usr/bin/env bash
# 8 件の CSV を取り込む。同じ引数では、2 回目は動かない
cd "$(dirname "$0")"
. ../lib.sh
reset

job job=import date=2026-12-08 file=orders-1208.csv
sql "SELECT count(*), sum(amount) FROM orders"
job job=import date=2026-12-08 file=orders-1208.csv
