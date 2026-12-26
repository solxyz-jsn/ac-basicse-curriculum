#!/usr/bin/env bash
cd "$(dirname "$0")"
. ../get-lib.sh
f=compose.yaml; [ "$1" = answer ] && f=answer/compose.yaml
export DB_PASSWORD=renshu-you COMPOSE_PROJECT_NAME=docker-ex APP_DIR=$PWD/../app
dc() { docker compose -f "$f" "$@"; }
trap 'dc down -v --rmi local > /dev/null 2>&1' EXIT
ok() { [ "$1" = 0 ] && echo "○ $2" || echo "× $2"; }
count() { for _ in $(seq 40); do r=$(curl -s http://localhost:18090/); [ -n "$r" ] && break; sleep 0.2; done; echo "$r"; }
dc down -v > /dev/null 2>&1

dc up -d --build > /dev/null 2>&1; sleep 2
[ "$(count)" = "商品 2 件" ]; ok $? "A はじめの起動で、アプリが動いている"
for _ in $(seq 50); do dc exec -T db psql -h 127.0.0.1 -U app order -c 'SELECT 1' > /dev/null 2>&1 && break; sleep 0.2; done
dc exec -T db psql -qU app order -c "INSERT INTO item VALUES (3, 'もも')" > /dev/null 2>&1
dc down > /dev/null 2>&1; dc up -d > /dev/null 2>&1; sleep 4
n=$(dc exec -T db psql -tAU app order -c 'SELECT count(*) FROM item' 2> /dev/null); [ "$n" = 3 ]; ok $? "B 止めて始めても、データが残る"
! grep -q himitsu "$f"; ok $? "C パスワードを、ファイルに書いていない"
! docker port docker-ex-db-1 2> /dev/null | grep -q '0\.0\.0\.0\|\[::\]'; ok $? "D DB が、ほかの PC から見えない"
