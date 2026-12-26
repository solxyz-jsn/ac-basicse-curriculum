. ../lib.sh
start_app
note "正しい"
call -H "$JSON" -d '{"customer": "青葉商事", "orderDate": "2026-12-08", "lines": [{"product": "P001", "quantity": 3}]}' "$URL/api/orders"
note "いくつも間違っている"
call -H "$JSON" -d '{"customer": " ", "orderDate": "2026-12-08", "deliveryDate": "2026-12-01", "lines": [{"product": "P001", "quantity": 0}, {"product": "", "quantity": 1000}]}' "$URL/api/orders"
note "@Valid を付け忘れた Controller に、同じものを送る"
call -H "$JSON" -d '{"customer": " ", "orderDate": "2026-12-08", "deliveryDate": "2026-12-01", "lines": [{"product": "P001", "quantity": 0}, {"product": "", "quantity": 1000}]}' "$URL/api/orders-unchecked"
note "数字のところに文字を送る"
call -H "$JSON" -d '{"customer": "青葉商事", "orderDate": "2026-12-08", "lines": [{"product": "P001", "quantity": "三"}]}' "$URL/api/orders"
