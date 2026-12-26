. ../lib.sh
start_app
log
note "ログインせずに、受注一覧を開く"
run "$STATUS" "$URL/orders"
log
note "ログイン画面は、確認の対象外"
run curl -s "$URL/login"
log
note "ログインしてから開く"
run "$STATUS" -c aoba.txt -d user=aoba "$URL/login"
log
run curl -s -b aoba.txt "$URL/orders"
log
