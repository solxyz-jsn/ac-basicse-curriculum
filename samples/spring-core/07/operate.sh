. ../lib.sh
start_app
note "2 件登録してから、件数を見る"
curl -s -o /dev/null -X POST "$URL/api/orders"
curl -s -o /dev/null -X POST "$URL/api/orders"
call "$URL/actuator/metrics/orders.registered"
note "止めずに、ログを詳しくする"
call -H "$JSON" -d '{"configuredLevel": "DEBUG"}' "$URL/actuator/loggers/com.example.orders"
curl -s -o /dev/null -X POST "$URL/api/orders"
log
note "見せると決めていないもの"
call "$URL/actuator/env"
