# 使い方: serve.sh ポート スクリプト。接続のたびにスクリプトを動かす。/tmp/stopped があれば止まったままにする
while :; do
  [ -e /tmp/stopped ] || nc -lk -p "$1" -e sh "/lab/$2"
  sleep 1
done
