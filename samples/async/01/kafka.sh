. ../lib.sh
up_kafka
k topics --create --topic orders --partitions 2 > /dev/null
note "注文の番号を鍵にして送る。同じ鍵のものは、同じ区画に入る"
printf '%s\n' A1:登録 B2:登録 C3:登録 A1:変更 B2:取消 A1:出荷 | k console-producer --topic orders --property parse.key=true --property key.separator=:
note "在庫の係が読む"
read_all stock
note "同じ係が、もう一度読む。続きから読むので、新しいものがなければ 0 件"
read_all stock | wc -l | tr -d ' '
note "後からできた分析の係も、はじめから全部読める"
read_all analytics | wc -l | tr -d ' '
