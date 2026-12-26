. ../lib.sh
run_app
note "引数で上書きする"
run_app --orders.fee=900
note "環境変数でも上書きできる。両方あれば、引数が勝つ"
SHOW="ORDERS_FEE=700" run_app
SHOW="ORDERS_FEE=700" run_app --orders.fee=900
note "本番用のプロファイルと、環境変数"
SHOW="WAREHOUSE_URL=https://warehouse.example.com" run_app --spring.profiles.active=prod
