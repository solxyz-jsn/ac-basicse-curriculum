. ../lib.sh
note "ない受注なのに、200 が返る"
call "$URL/bad/getOrder?id=99"
note "番号だけを見て動くプログラムは、成功だと思う"
curl -sf -o /dev/null "$URL/bad/getOrder?id=99" && echo "成功しました"
curl -sf -o /dev/null "$URL/orders/99" || echo "失敗しました"
