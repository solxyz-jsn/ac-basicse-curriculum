#!/usr/bin/env bash
cd "$(dirname "$0")"
. ../lib.sh
start_ap 1

note "頼む先だけを書いた設定(plain.conf)"
start_web nginx plain.conf
get "$URL/order/headers"
get "$URL/order/done"
echo
note "proxy_pass の最後に / を付けた設定(slash.conf)"
start_web nginx slash.conf
get "$URL/order/list"
