. ../lib.sh
start_app
log
run curl -s "$URL/hello"
log
run curl -s "$URL/hello?name=%E9%9D%92%E8%91%89"
log
stop_app
log
