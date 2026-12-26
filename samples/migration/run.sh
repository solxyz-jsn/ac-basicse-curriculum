#!/usr/bin/env bash
# 01/setup.sql で移行元のデータを作り直してから、SQL を 1 本動かす
#   bash run.sh 01/profile.sql
cd "$(dirname "$0")"
tmp=$(mktemp -d); trap 'rm -rf "$tmp"' EXIT
cat 01/setup.sql "$1" > "$tmp/run.sql"
bash ../db-lab/run.sh "$tmp/run.sql"
