# app の写しに、調べたいファイルを入れて、3 つの道具を動かす
. "$(dirname "${BASH_SOURCE[0]}")/../utf8.sh"
ROOT=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
TMP=$(mktemp -d)
trap 'rm -rf "$TMP"' EXIT
note() { echo "# $*"; }
# inspect ファイル...  見つかったものを行の順に出す
inspect() {
  [ -d "$TMP/app" ] || { cp -R "$ROOT/app" "$TMP/app"; rm -rf "$TMP/app/target"; }
  [ $# -gt 0 ] && cp "$@" "$TMP/app/src/main/java/com/example/"
  (cd "$TMP/app" && mvn -B -q clean compile checkstyle:checkstyle pmd:pmd spotbugs:spotbugs) > "$TMP/mvn.log" 2>&1 || { tail -20 "$TMP/mvn.log"; exit 1; }
  java -Dstdout.encoding=UTF-8 "$ROOT/Findings.java" "$TMP/app/target"
}
