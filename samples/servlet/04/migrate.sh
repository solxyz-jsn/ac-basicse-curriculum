. ../lib.sh
LIB=../target/lib
OLD=../target/lib-old
note "1. 古いソースを、Tomcat 11 でコンパイルする"
compile() { javac -J-Duser.language=en -encoding UTF-8 -cp "$1" -d "$2" "$3" 2>&1 | sed "s#$TMP/##" | grep -v '^Note'; }
compile "$LIB/*" "$TMP/x" old/HelloServlet.java | head -3
note "2. 昔コンパイルした class を、そのまま Tomcat 11 に載せる"
compile "$OLD/*" "$TMP/old" old/HelloServlet.java
run_app "$LIB/*$SEP$TMP/old"
note "3. 古い API の jar も一緒に入れてみる"
run_app "$LIB/*$SEP$OLD/*$SEP$TMP/old"
note "4. import を書き換えて、コンパイルし直す"
mkdir -p "$TMP/src"
java ToJakarta.java old/HelloServlet.java "$TMP/src/HelloServlet.java"
compile "$LIB/*" "$TMP/new" "$TMP/src/HelloServlet.java"
CP="$LIB/*$SEP$TMP/new" start_app
run curl -s "$URL/hello"
