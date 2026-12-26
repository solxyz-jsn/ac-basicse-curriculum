#!/usr/bin/env bash
cd "$(dirname "$0")"
node mock.mjs 18098 > /dev/null & pid=$!
trap 'kill $pid; wait $pid 2> /dev/null' EXIT
for _ in $(seq 50); do curl -s -o /dev/null http://localhost:18098/orders && break; sleep 0.1; done
echo "# 仕様書だけで動く、にせのサーバー"
echo '$ curl http://localhost:18098/orders/A001'
curl -s http://localhost:18098/orders/A001; echo
echo '$ curl -H "Prefer: code=404" http://localhost:18098/orders/A001'
curl -s -H "Prefer: code=404" http://localhost:18098/orders/A001; echo
echo; echo "# 仕様の変更は、使っている人を壊すか"
echo '$ node diff.mjs ../api/order.yaml next.yaml'
node diff.mjs ../api/order.yaml next.yaml; echo "終了コード $?"
