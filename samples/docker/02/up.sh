#!/usr/bin/env bash
cd "$(dirname "$0")"
. ../get-lib.sh
export DB_PASSWORD=renshu-you COMPOSE_PROJECT_NAME=docker-lab
dc() { docker compose "$@"; }
trap 'dc down -v --rmi local > /dev/null 2>&1' EXIT
get() { curl -s http://localhost:18090/; }
wait_app() { for _ in $(seq 50); do [ -n "$(get)" ] && return; sleep 0.2; done; }
step() { echo "\$ $*"; }

echo "# 1 DB が使えるまで待たずに、アプリを始める"
dc -f compose.yaml -f compose.nowait.yaml up -d --build > /dev/null 2>&1
sleep 2
echo "アプリの記録: $(dc logs --no-log-prefix app | tail -1)"
echo "アプリの状態: $(docker inspect -f '{{.State.Status}}(終了コード {{.State.ExitCode}})' docker-lab-app-1)"
dc down -v > /dev/null 2>&1

echo; echo "# 2 使えるまで待つ"
step docker compose up -d; dc up -d > /dev/null 2>&1; wait_app
step curl http://localhost:18090/; get

echo; echo "# 3 データを足して、箱を捨てて、作り直す"
dc exec -T db psql -qU app order -c "INSERT INTO item VALUES (4, 'もも')"
step docker compose down; dc down > /dev/null 2>&1
step docker compose up -d; dc up -d > /dev/null 2>&1; wait_app
step curl http://localhost:18090/; get

echo; echo "# 4 データの置き場所(ボリューム)も捨てる"
step docker compose down -v; dc down -v > /dev/null 2>&1
step docker compose up -d; dc up -d > /dev/null 2>&1; wait_app
step curl http://localhost:18090/; get

echo; echo "# 5 パスワードを書き忘れた"
(unset DB_PASSWORD; docker compose config 2>&1 | tail -1 | sed 's/^.*required variable/required variable/')
