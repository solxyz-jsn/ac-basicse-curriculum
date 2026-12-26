#!/usr/bin/env bash
# 2 万件を書く。確定とまとめ方を変える。time=1 を付けると、かかった時間が出る
cd "$(dirname "$0")"
. ../lib.sh
for args in "commit=1 batch=false" "commit=1000 batch=false" "commit=1000 batch=true"; do
  reset
  docker exec -i db-lab psql -X -q -U app -d lab -c 'CREATE TABLE copied (id integer PRIMARY KEY, memo text)'
  job job=write $args $TIME
done
