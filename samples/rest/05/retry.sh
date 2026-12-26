. ../lib.sh
body='{"orderId": 1, "amount": 500}'
note "番号なしで 2 回。返事が届かず、呼ぶ側がやり直した"
curl -s -H "$JSON" -d "$body" "$URL/payments"; echo
curl -s -H "$JSON" -d "$body" "$URL/payments"; echo
note "番号を付けて 2 回"
curl -s -H "$JSON" -H 'Idempotency-Key: 7f3a' -d "$body" "$URL/payments"; echo
curl -s -H "$JSON" -H 'Idempotency-Key: 7f3a' -d "$body" "$URL/payments"; echo
note "同じ番号で、違う金額"
call -H "$JSON" -H 'Idempotency-Key: 7f3a' -d '{"orderId": 1, "amount": 900}' "$URL/payments"
note "登録された支払い"
curl -s "$URL/payments"; echo
