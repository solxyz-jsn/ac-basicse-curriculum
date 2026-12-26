. ../lib.sh
start_app
note "取り消せた"
call -H "$JSON" -d '{"reason": "誤入力"}' "$URL/api/orders/1/cancel"
log
note "業務の決まりで断る"
call -H "$JSON" -d '{"reason": "誤入力"}' "$URL/api/orders/2/cancel"
call -H "$JSON" -d '{"reason": "誤入力"}' "$URL/api/orders/99/cancel"
log
note "入力の誤り"
call -H "$JSON" -d '{"reason": ""}' "$URL/api/orders/2/cancel"
note "Spring が見つけた誤り"
call "$URL/api/orders/2/cancel"
