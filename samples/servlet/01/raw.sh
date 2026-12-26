. ../lib.sh
start_app
note "送ったもの(>)と、届いたもの(<)を、そのまま見る"
wire -d customer=aoba "$URL/orders"
