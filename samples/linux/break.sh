#!/usr/bin/env bash
# 練習用サーバーをわざと壊す
#   bash break.sh 番号   決まった場所を壊す(1〜4)
#   bash break.sh quiz   どこかを 1 か所壊す。答えは start.sh を動かしたときに表示する
cd "$(dirname "$0")" || exit 1
on_server() { docker compose exec -T ap01 bash -c "$1" > /dev/null 2>&1; }
n=$1
[ "$n" = quiz ] && n=$((RANDOM % 4 + 1))
case "$n" in
  1) on_server 'runuser -u app -- dd if=/dev/zero of=/var/log/order/debug-20261219.log bs=1M count=64
      while echo "$(date "+%F %T.000") INFO  [main] HealthCheck - 正常です" >> /var/log/order/app.log; do :; done; sleep 6' ;;
  2) on_server 'chown root:root /opt/order/conf/order.conf; chmod 600 /opt/order/conf/order.conf; systemctl restart order; sleep 1' ;;
  3) on_server 'systemd-run --uid=app --unit=monthly-report /opt/order/bin/monthly-report.sh; sleep 2' ;;
  4) on_server 'sed -i s/INTERVAL=5/INTERVAL=5byou/ /opt/order/conf/order.conf; systemctl restart order; sleep 1' ;;
  *) echo "1〜4 の番号か quiz を指定してください" >&2; exit 1 ;;
esac
if [ "$1" = quiz ]; then
  echo "$n" > .quiz
  echo "どこかを 1 か所壊しました"
else
  echo "壊しました($n)"
fi
