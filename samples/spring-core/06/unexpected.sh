. ../lib.sh
start_app
note "予想していない失敗"
call -H "$JSON" -d '{"reason": "db"}' "$URL/api/orders/1/cancel"
log
