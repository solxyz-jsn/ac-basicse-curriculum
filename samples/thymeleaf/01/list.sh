. ../../spring-core/lib.sh
start_app
call "$URL/orders"
call -G --data-urlencode customer=存在しない "$URL/orders"
