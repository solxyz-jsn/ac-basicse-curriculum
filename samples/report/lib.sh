# サンプルをコンパイルし、部品の場所を調べる。各レッスンの .sh が読み込む
ROOT=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
. "$(dirname "${BASH_SOURCE[0]}")/../utf8.sh"
if [ -z "$REPORT_READY" ]; then
  (cd "$ROOT" && mvn -B -q compile dependency:build-classpath -Dmdep.outputFile=target/cp.txt) || exit 1
  export REPORT_READY=1
fi
OUT=$ROOT/target/out; mkdir -p "$OUT"
# run クラス [引数…]。JAVA_OPTS で、使えるメモリーなどを変えられる
run() { (cd "$ROOT" && java $JAVA_OPTS -Djava.awt.headless=true -Dstdout.encoding=UTF-8 -cp "target/classes:$(cat target/cp.txt)" "$@" 2>&1 | grep -v "Log4j API could not"); }
