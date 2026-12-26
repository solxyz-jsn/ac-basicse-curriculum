. ../lib.sh
start_app
run curl -s -c aoba.txt -d user=aoba "$URL/login"
run curl -s -b aoba.txt "$URL/me"
stop_app
start_app
note "アプリを起動し直した後に、同じ Cookie を送る"
run curl -s -b aoba.txt "$URL/me"
