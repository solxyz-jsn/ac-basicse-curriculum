. ../lib.sh
note "項目の誤り。まとめて返る"
call -H "$JSON" -d '{"customerCode": " ", "quantity": 1000}' "$URL/orders"
note "業務の断り"
call -X POST "$URL/orders/2/cancellation"
note "ない URL や、形式の違いも、同じ形になる"
call "$URL/orderz"
call -d quantity=1 "$URL/orders"
