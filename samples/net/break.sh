#!/usr/bin/env bash
# 練習環境をわざと壊す
#   bash break.sh 番号   決まった場所を壊す(1〜4)
#   bash break.sh quiz   どこかを 1 か所壊す。答えは fix.sh を動かしたときに表示する
cd "$(dirname "$0")" || exit 1
in_lab() { docker compose exec -T "$@" > /dev/null 2>&1; }
n=$1
[ "$n" = quiz ] && n=$((RANDOM % 4 + 1))
case "$n" in
  1) in_lab pc sh -c 'echo "172.28.10.30 web" >> /etc/hosts' ;;
  2) in_lab web ip route add blackhole 172.28.10.10 ;;
  3) in_lab web sh -c 'touch /tmp/stopped; pkill nc' ;;
  4) in_lab app sh -c 'touch /tmp/stopped; pkill nc' ;;
  *) echo "1〜4 の番号か quiz を指定してください" >&2; exit 1 ;;
esac
if [ "$1" = quiz ]; then
  echo "$n" > .quiz
  echo "どこかを 1 か所壊しました"
else
  echo "壊しました($n)"
fi
