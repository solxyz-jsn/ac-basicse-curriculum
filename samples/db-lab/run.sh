#!/usr/bin/env bash
# DB 設計と、トランザクションの練習環境。SQL を、毎回まっさらな DB で動かす
#   bash ../db-lab/run.sh 01/anomaly.sql    SQL を 1 本動かす
#   bash ../db-lab/run.sh 03/max.steps      2 人(A と B)が同時に操作する手順を動かす
#   bash ../db-lab/run.sh up                DB を動かすだけ。アプリのサンプルで使う
#   bash ../db-lab/run.sh psql              自分で SQL を打つ(2 つのターミナルで開くと、2 人になる)
#   bash ../db-lab/run.sh stop              練習用の DB を片付ける
NAME=db-lab
LAB=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)

if [ "$1" = stop ]; then
  docker rm -f $NAME > /dev/null && echo "片付けました"
  exit
fi

if [ -z "$(docker ps -q -f "name=^$NAME\$")" ]; then
  docker rm -f $NAME > /dev/null 2>&1
  docker run -d --name $NAME -e POSTGRES_USER=app -e POSTGRES_PASSWORD=app -e POSTGRES_DB=lab \
    -p 127.0.0.1:15432:5432 postgres:18-alpine > /dev/null || exit 1
  # 初期化の途中の起動と区別するため、TCP でつながるまで待つ
  for _ in $(seq 60); do
    docker exec $NAME pg_isready -q -h 127.0.0.1 -U app -d lab && break
    sleep 0.5
  done
fi

[ "$1" = up ] && exit

psql="psql -X -q -U app -d lab"
if [ "$1" = psql ]; then
  exec docker exec -it $NAME psql -X -U app -d lab
fi

docker exec -i $NAME $psql -c 'SET client_min_messages = warning; DROP SCHEMA public CASCADE; CREATE SCHEMA public' || exit 1
case $1 in
  *.sql) docker exec -i $NAME sh -c "$psql -f - 2>&1" < "$1" | sed 's/^psql:<stdin>:[0-9]*: //' ;;
  *.steps) node "$LAB/two.mjs" "$1" ;;
  *) echo "使い方: bash run.sh <SQL か .steps のファイル>"; exit 1 ;;
esac
