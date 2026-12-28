# Tomcat を work/ に置く。deploy.sh などが読み込む
VERSION=11.0.30
SHA1=798782bcb8def41d6df87ab54d90067bbe9896b6
WORK=$PWD/work
. "$(dirname "${BASH_SOURCE[0]}")/../../utf8.sh"
export CATALINA_HOME=$WORK/tomcat
PORT=18095
note() { echo "# $*"; }

if [ ! -d "$WORK/tomcat-$VERSION" ]; then
  mkdir -p "$WORK"
  curl -fsSL -o "$WORK/tomcat.tar.gz" \
    "https://repo1.maven.org/maven2/org/apache/tomcat/tomcat/$VERSION/tomcat-$VERSION.tar.gz" || exit 1
  actual=$( (sha1sum "$WORK/tomcat.tar.gz" 2> /dev/null || shasum "$WORK/tomcat.tar.gz") | cut -d' ' -f1)
  [ "$actual" = "$SHA1" ] || { echo "ダウンロードしたファイルが違う"; exit 1; }
  mkdir "$WORK/tomcat-$VERSION" && tar xzf "$WORK/tomcat.tar.gz" -C "$WORK/tomcat-$VERSION" --strip-components 1
fi

# まっさらな Tomcat を作る。はじめから入っている見本のアプリは消す
fresh() {
  rm -rf "$CATALINA_HOME"
  cp -R "$WORK/tomcat-$VERSION" "$CATALINA_HOME"
  rm -rf "$CATALINA_HOME"/webapps/*
  # 待つ番号と、同時に働く人(スレッド)の数
  sed -i.bak -e 's/port="8005"/port="-1"/' \
    -e "s/<Connector port=\"8080\" protocol=\"HTTP\/1.1\"/<Connector port=\"$PORT\" protocol=\"HTTP\/1.1\" address=\"127.0.0.1\" maxThreads=\"${THREADS:-200}\" minSpareThreads=\"1\"/" \
    "$CATALINA_HOME/conf/server.xml"
}
start() {
  java -Duser.language=en -Dcatalina.home="$CATALINA_HOME" -Djava.io.tmpdir="$CATALINA_HOME/temp" -Dstdout.encoding=UTF-8 \
    -cp "$CATALINA_HOME/bin/bootstrap.jar:$CATALINA_HOME/bin/tomcat-juli.jar" org.apache.catalina.startup.Bootstrap start \
    > "$CATALINA_HOME/logs/catalina.out" 2>&1 &
  TOMCAT=$!
  for _ in $(seq 150); do grep -q 'Server startup in' "$CATALINA_HOME/logs/catalina.out" && return; sleep 0.2; done
  tail -20 "$CATALINA_HOME/logs/catalina.out"; exit 1
}
stop() { [ -n "$TOMCAT" ] && kill "$TOMCAT" && wait "$TOMCAT" 2> /dev/null; TOMCAT=; }
trap stop EXIT
get() {
  echo "\$ curl http://localhost:$PORT$1"
  echo "$(curl -s -o "$WORK/body" -w '%{http_code}' "http://localhost:$PORT$1") $(grep -v '^<!doctype' "$WORK/body" | head -3)"
}

# WAR を作る。中身は、クラスと web.xml を決まった場所に置いた ZIP
make_war() {
  rm -rf "$WORK/war" && mkdir -p "$WORK/war/WEB-INF/classes"
  javac -encoding UTF-8 -cp "$CATALINA_HOME/lib/servlet-api.jar" -d "$WORK/war/WEB-INF/classes" src/*.java
  cp "${WEBXML:-src/web.xml}" "$WORK/war/WEB-INF/web.xml"
  jar --create --file "$WORK/order.war" -C "$WORK/war" .
}
