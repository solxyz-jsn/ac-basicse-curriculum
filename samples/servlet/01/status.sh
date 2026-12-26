. ../lib.sh
start_app
run "$STATUS" "$URL/hello"
run "$STATUS" "$URL/nothing"
run "$STATUS" "$URL/orders"
run "$STATUS" -d customer= "$URL/orders"
run "$STATUS" "$URL/broken"
