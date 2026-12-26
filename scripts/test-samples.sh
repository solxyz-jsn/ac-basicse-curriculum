#!/usr/bin/env bash
# samples/ のコードを実際に動かす。レッスンはこのファイルを本文に取り込むので、
# ここが通れば「本文のコードは動く」ことになる。CI(.github/workflows/check.yml)から呼ぶ。
#   - pom.xml があるディレクトリ: mvn clean verify(テストと JaCoCo の網羅率チェック。
#     samples/sql は lessons/ の SQL を PostgreSQL のコンテナで実行し、.out と比べる)
#     マルチモジュールの子(1 つ上に pom.xml がある)は、親のビルドに含まれるので飛ばす
#   - gradlew があるディレクトリ: ./gradlew clean build
#   - test.sh があるディレクトリ: bash test.sh(手順そのものを確かめるサンプル)
#   - Main.java があるディレクトリ: java Main.java の出力を expected.txt と比べる
# 各テストの入力は /dev/null にする。ssh などが入力を読むと、残りのテストの一覧が消えて黙って飛ばされる
set -euo pipefail
cd "$(dirname "$0")/../samples"
fail=0

while IFS= read -r pom; do
  dir=$(dirname "$pom")
  [ -f "$dir/../pom.xml" ] && continue
  echo "== mvn verify: $dir"
  (cd "$dir" && mvn -B -q clean verify < /dev/null) || { echo "FAILED: $dir"; fail=1; }
done < <(find . -name pom.xml -not -path '*/target/*' -not -path '*/work/*' | sort)

while IFS= read -r gradlew; do
  dir=$(dirname "$gradlew")
  echo "== gradlew build: $dir"
  (cd "$dir" && ./gradlew -q clean build < /dev/null) || { echo "FAILED: $dir"; fail=1; }
done < <(find . -name gradlew | sort)

while IFS= read -r script; do
  dir=$(dirname "$script")
  echo "== bash test.sh: $dir"
  (cd "$dir" && bash test.sh < /dev/null) || { echo "FAILED: $dir"; fail=1; }
done < <(find . -name test.sh | sort)

while IFS= read -r main; do
  dir=$(dirname "$main")
  [ -f "$dir/pom.xml" ] && continue
  echo "== java Main.java: $dir"
  if [ -f "$dir/expected.txt" ]; then
    (cd "$dir" && diff -u expected.txt <(java Main.java)) || { echo "FAILED: $dir(出力が expected.txt と違う)"; fail=1; }
  else
    (cd "$dir" && java Main.java > /dev/null) || { echo "FAILED: $dir"; fail=1; }
  fi
done < <(find . -name Main.java -not -path '*/target/*' -not -path '*/src/*' | sort)

exit $fail
