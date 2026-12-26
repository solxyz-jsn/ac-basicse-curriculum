#!/usr/bin/env bash
cd "$(dirname "$0")"
. ./tomcat.sh
note "同時に働く人(maxThreads)を 2 人にして、2 秒かかる処理を 4 つ同時に頼む"
THREADS=2 fresh; make_war
cp "$WORK/order.war" "$CATALINA_HOME/webapps/order.war"
start
for i in 1 2 3 4; do
  curl -s -o /dev/null -w '%{http_code} %{time_total}\n' "http://localhost:$PORT/order/list?ms=2000" > "$WORK/t$i" &
done
sleep 0.5
echo "スレッドダンプで、OrderServlet を動かしている人: $(jstack "$TOMCAT" | grep -c 'OrderServlet.doGet(') 人"
for i in 1 2 3 4; do while [ ! -s "$WORK/t$i" ]; do sleep 0.2; done; done
cat "$WORK"/t? | awk '{ printf "%s 約 %d 秒\n", $1, $2 + 0.5 }' | sort -k3n
