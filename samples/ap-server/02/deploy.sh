#!/usr/bin/env bash
cd "$(dirname "$0")"
. ./tomcat.sh
note "webapps に、order.war と、同じものを ROOT.war という名前で置く"
fresh; make_war
cp "$WORK/order.war" "$CATALINA_HOME/webapps/order.war"
cp "$WORK/order.war" "$CATALINA_HOME/webapps/ROOT.war"
start
get /order/list
get /list
echo "\$ ls webapps"; LC_ALL=C ls "$CATALINA_HOME/webapps"
stop

echo
note "起動のときに失敗するアプリを置く。Tomcat は動いている"
fresh
WEBXML=src/web-broken.xml make_war
cp "$WORK/order.war" "$CATALINA_HOME/webapps/order.war"
start
get /order/list | sed 's/<.*//'
echo "\$ grep SEVERE logs/catalina.out"
grep -o 'SEVERE.*' "$CATALINA_HOME/logs/catalina.out" | head -4 | cut -c1-150
echo "\$ grep 'Caused by\|ClassNotFound' logs/catalina.out"
grep -o 'java.lang.ClassNotFoundException.*' "$CATALINA_HOME/logs/catalina.out" | sort -u | head -3
