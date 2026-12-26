. ../lib.sh
quiet terraform apply
# 障害対応で、サーバーの設定を手で書き換えた。コードには書いていない
run sh -c 'echo "port=9090" > servers/ap1.conf'
run terraform plan
run terraform apply
run cat servers/ap1.conf
