#!/usr/bin/env bash
cd "$(dirname "$0")"
D3=$PWD
cd ../02 && . ./tomcat.sh && cd "$D3"
# 同じ名前の部品を、サーバーの共通の場所と、アプリの中の両方に置く
build() {
  fresh
  mkdir -p "$WORK/v1" "$WORK/v2" && rm -rf "$WORK/war" && mkdir -p "$WORK/war/WEB-INF/lib" "$WORK/war/WEB-INF/classes" "$WORK/src"
  sed 's/@@/1.0(サーバーの共通の部品)/' src/Ver.java > "$WORK/src/Ver.java"
  javac -encoding UTF-8 -d "$WORK/v1" "$WORK/src/Ver.java" && jar --create --file "$CATALINA_HOME/lib/ver.jar" -C "$WORK/v1" .
  sed 's/@@/2.0(アプリに入れた部品)/' src/Ver.java > "$WORK/src/Ver.java"
  javac -encoding UTF-8 -d "$WORK/v2" "$WORK/src/Ver.java" && jar --create --file "$WORK/war/WEB-INF/lib/ver.jar" -C "$WORK/v2" .
  javac -encoding UTF-8 -cp "$CATALINA_HOME/lib/servlet-api.jar:$WORK/v2" -d "$WORK/war/WEB-INF/classes" src/WhichServlet.java
  cp src/web.xml "$WORK/war/WEB-INF/"
  jar --create --file "$WORK/order.war" -C "$WORK/war" .
}
note "Tomcat のはじめの動き"
build
mkdir -p "$CATALINA_HOME/conf/Catalina/localhost" && cp order.xml "$CATALINA_HOME/conf/Catalina/localhost/order.xml"
start; get /order/which; stop
echo
note "サーバーの側を先に探す設定(多くの商用サーバーの、はじめの動きをまねる)"
build
mkdir -p "$CATALINA_HOME/conf/Catalina/localhost" && cp order-parent-first.xml "$CATALINA_HOME/conf/Catalina/localhost/order.xml"
start; get /order/which; stop
echo
note "サーバーの側に設定を置かず、WAR だけを置く"
build
cp "$WORK/order.war" "$CATALINA_HOME/webapps/"
start; get /order/which
