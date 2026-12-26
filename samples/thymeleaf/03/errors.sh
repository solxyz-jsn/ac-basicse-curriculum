. ../../spring-core/lib.sh
start_app
note "得意先は空、数量は範囲の外"
call -d customer= -d quantity=1000 "$URL/orders/confirm" | grep -v '^HTTP\|^Content\|DOCTYPE\|head>\|meta\|html'
note "数量に文字"
call -d customer=aoba -d quantity=abc "$URL/orders/confirm" | grep 'curl\|quantity\|<span'
