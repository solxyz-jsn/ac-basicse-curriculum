#!/usr/bin/env bash
cd "$(dirname "$0")"
. ../lib.sh
conf=nginx.conf; [ "$1" = answer ] && conf=answer/nginx.conf
start_ap 1; start_ap 2
start_web nginx "$conf"
ok() { [ "$2" = "$3" ] && echo "○ $1" || echo "× $1($3 のはずが $2)"; }

get "$URL/order/login" > /dev/null
ok "A ログインの後、4 回とも自分の画面が出る" "$(for _ in 1 2 3 4; do get "$URL/order/me"; done | grep -c 佐藤)" 4
ok "B 登録の後の移動先が https" "$(get -H 'X-Forwarded-Proto: https' "$URL/order/done" | sed -n 's/.*→ \([a-z]*\):.*/\1/p')" https
head -c 1100000 /dev/zero > "$TMP/big"
ok "C 1.1 MB の PDF を送れる" "$(get --data-binary "@$TMP/big" -H 'Expect:' "$URL/order/list" | sed -n 2p)" 200
