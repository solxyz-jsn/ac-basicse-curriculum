#!/usr/bin/env bash
# 新しい版を入れる。使える状態にならなければ、前の版に戻す
#   bash deploy.sh 置くもののフォルダ 版
set -euo pipefail
BASE=${BASE:?} PORT=${PORT:?}
src=$1 version=$2
new=$BASE/releases/$version

# #region steps
restart() {   # current が指している版を動かす。本番では systemctl restart
  [ -f "$BASE/pid" ] && kill "$(cat "$BASE/pid")" 2> /dev/null && sleep 0.3
  java "$APP" "$BASE/current" "$PORT" > "$BASE/app.log" 2>&1 & echo $! > "$BASE/pid"
}
healthy() {   # プロセスがあるかではなく、使えるかを聞く
  for _ in $(seq 25); do
    [ "$(curl -s -o /dev/null -w '%{http_code}' "http://localhost:$PORT/health")" = 200 ] && return 0
    sleep 0.2
  done
  return 1
}
switch() { ln -sfn "$1" "$BASE/current"; }

old=$(readlink "$BASE/current" || true)
[ -e "$new" ] && { echo "$version は、もう置いてある"; exit 1; }
mkdir -p "$BASE/releases" && cp -R "$src" "$new"
echo "1 $version を置いた(まだ、だれも使っていない)"
switch "$new"; restart
echo "2 切り替えた"
if healthy; then
  echo "3 使える状態になった"
else
  echo "3 使える状態にならない: $(curl -s "http://localhost:$PORT/health" || echo 返事がない)"
  [ -n "$old" ] || exit 1
  switch "$old"; restart; healthy
  echo "4 $(basename "$old") に戻した"
  exit 1
fi
# #endregion steps
# 古い版は、戻すために 2 つ残す
ls -1t "$BASE/releases" | tail -n +4 | while read -r v; do rm -rf "${BASE:?}/releases/$v"; done
