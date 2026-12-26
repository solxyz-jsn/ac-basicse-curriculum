#!/usr/bin/env bash
cd "$(dirname "$0")"
export LC_ALL=${LC_ALL:-en_US.UTF-8}
V=2.0.0
JAR=$PWD/work/google-java-format-$V-all-deps.jar
if [ ! -f "$JAR" ]; then
  mkdir -p work
  curl -fsSL -o "$JAR.tmp" "https://repo1.maven.org/maven2/com/google/googlejavaformat/google-java-format/$V/google-java-format-$V-all-deps.jar" || exit 1
  sum=$( (sha1sum "$JAR.tmp" 2> /dev/null || shasum "$JAR.tmp") | cut -d' ' -f1)
  [ "$sum" = 508df3094e69210384c2ac08dea624c0064bf44e ] || { echo "ダウンロードしたファイルが違う"; exit 1; }
  mv "$JAR.tmp" "$JAR"
fi
fmt() { java -jar "$JAR" "$@"; }
T=$(mktemp -d); trap 'rm -rf "$T"' EXIT
count() { diff "$1" "$2" | grep -c '^[<>]'; }

echo "# そろえる前"; cat Before.java
echo; echo "# そろえた後"; fmt Before.java | tee "$T/a.java"
fmt Fixed.java > "$T/b.java"
echo; echo "# 「沖縄も 500 円を足す」という直しで、変わる行の数(消した行 + 足した行)"
echo "書式もまとめて直した: $(count Before.java "$T/b.java") 行"
echo "先に書式だけをそろえておいた: $(count "$T/a.java" "$T/b.java") 行"
echo; echo "# CI で確かめる(そろっていなければ、名前を出して失敗する)"
fmt --dry-run --set-exit-if-changed Before.java; echo "終了コード $?"
cp "$T/a.java" "$T/Fee.java"; (cd "$T" && fmt --dry-run --set-exit-if-changed Fee.java); echo "そろえた後の終了コード $?"
