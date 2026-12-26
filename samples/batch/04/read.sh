#!/usr/bin/env bash
# 60 万件を、メモリ 64 MB のアプリで読む
cd "$(dirname "$0")"
. ../lib.sh
reset
docker exec -i db-lab psql -X -q -U app -d lab <<'SQL'
CREATE TABLE big AS SELECT i AS id, repeat('受注のメモ', 10) AS memo FROM generate_series(1, 600000) i;
SQL

JVM=-Xmx64m
echo "# 何も指定しない"
job job=read fetch=0 autocommit=false
echo "# 1000 件ずつ"
job job=read fetch=1000 autocommit=false
echo "# 1000 件ずつのつもりで、自動コミットのまま"
job job=read fetch=1000 autocommit=true
