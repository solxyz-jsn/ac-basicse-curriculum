. ../lib.sh
start_app
call "$URL/actuator/health"
note "倉庫との接続が切れた"
curl -s -X POST "$URL/practice/warehouse?connected=false"
call "$URL/actuator/health"
note "止まったのではなく、つながる相手が落ちている"
call "$URL/actuator/health/liveness"
