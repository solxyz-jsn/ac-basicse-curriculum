#!/usr/bin/env bash
# 受注アプリの代わり。一定の間隔でログを書き続ける
set -euo pipefail
source /opt/order/conf/order.conf

log() { echo "$(date '+%Y-%m-%d %H:%M:%S.%3N') $1" >> /var/log/order/app.log; }

log "INFO  [main] OrderApplication - 起動しました"
while true; do
  log "INFO  [main] HealthCheck - 正常です"
  sleep "$INTERVAL"
done
