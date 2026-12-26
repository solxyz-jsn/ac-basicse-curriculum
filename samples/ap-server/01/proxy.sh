#!/usr/bin/env bash
cd "$(dirname "$0")"
. ../lib.sh
start_ap 1
start_web nginx nginx.conf

note "Web サーバーが自分で返す / AP サーバーに頼む"
get "$URL/"
get "$URL/order/list"
echo
note "AP サーバーに届いたもの"
get "$URL/order/headers"
get "$URL/order/done"
echo
note "AP サーバーが遅い(2 秒まで待つ設定で、3 秒かかる)"
get "$URL/order/slow"
weblog
echo
note "大きなファイルを送る(1 MB まで)"
head -c 1100000 /dev/zero > "$TMP/big"
get --data-binary "@$TMP/big" -H 'Expect:' "$URL/order/list" | sed "s#@$TMP/#@#"
echo
note "AP サーバーが止まっている"
stop_ap 1
get "$URL/order/list"
weblog
get "$URL/"
