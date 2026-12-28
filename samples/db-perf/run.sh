#!/usr/bin/env bash
# SQL 性能の練習環境。毎回同じデータを入れ直してから、SQL を動かす
#   bash run.sh 01/scan.sql   setup.sql のデータを作り、SQL を 1 本動かす(数秒かかる)
#   bash run.sh psql          データを作り、自分で SQL を打つ
#   bash run.sh stop          練習用の DB を片付ける
NAME=db-perf
HERE=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)

if [ "$1" = stop ]; then
  docker rm -f $NAME > /dev/null && echo "片付けました"
  exit
fi

if [ -z "$(docker ps -q -f "name=^$NAME\$")" ]; then
  docker rm -f $NAME > /dev/null 2>&1
  # 自動の統計の更新を止め、並列の実行も止めて、計画を毎回同じにする。本番ではどちらも止めない
  docker run -d --name $NAME -e POSTGRES_USER=app -e POSTGRES_PASSWORD=app -e POSTGRES_DB=lab postgres:18-alpine \
    -c shared_preload_libraries=pg_stat_statements -c autovacuum=off \
    -c max_parallel_workers_per_gather=0 -c jit=off -c default_statistics_target=1000 > /dev/null || exit 1
  # 初期化の途中の起動と区別するため、TCP でつながるまで待つ
  for _ in $(seq 60); do
    docker exec $NAME pg_isready -q -h 127.0.0.1 -U app -d lab && break
    sleep 0.5
  done
fi

psql="psql -X -q -U app -d lab"
{ echo 'SET client_min_messages = warning; DROP SCHEMA public CASCADE; CREATE SCHEMA public; SET client_min_messages = notice;'
  cat "$HERE/setup.sql"; } | docker exec -i $NAME $psql -v ON_ERROR_STOP=1 -f - || exit 1

case $1 in
  psql) exec docker exec -it $NAME psql -X -U app -d lab ;;
  *.sql) docker exec -i $NAME sh -c "$psql -f - 2>&1" < "$1" \
    | sed 's/^psql:<stdin>:[0-9]*: //; / Planning:$/,+1d' ;;  # 計画を立てるときに読んだ量は、ここでは見ないので省く
  *) echo "使い方: bash run.sh <SQL のファイル>"; exit 1 ;;
esac
