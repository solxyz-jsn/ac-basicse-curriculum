. ../lib.sh
start_app
call "$URL/api/orders"
note "日本語は、URL に使える形に変換して送る(-G --data-urlencode)"
call -G --data-urlencode customer=若松 "$URL/api/orders"
call "$URL/api/orders/99"
call -H "$JSON" -d '{"customer": "みなと文具", "quantity": 5}' "$URL/api/orders"
call -X PUT -H "$JSON" -d '{"customer": "みなと文具", "quantity": 8}' "$URL/api/orders/3"
call -X DELETE "$URL/api/orders/3"
call -X DELETE "$URL/api/orders/3"
