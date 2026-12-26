. ../../spring-core/lib.sh
start_app
note "確認画面"
call -d customer=aoba -d quantity=3 "$URL/orders/confirm" | grep 'curl\|HTTP\|h1\|<dt\|hidden'
note "登録する。完了画面への移動が返る"
call -c "$TMP/c" -d customer=aoba -d quantity=3 "$URL/orders" | sed 's/ -c [^ ]*//; s/;jsessionid=[0-9A-F]*//'
note "移動先を開く"
curl -s -b "$TMP/c" "$URL/orders/complete" | grep 'h1\|番号'
note "再読み込みする"
curl -s -b "$TMP/c" "$URL/orders/complete" | grep 'h1\|番号'
note "登録されたもの"
curl -s "$URL/practice/orders"; echo
