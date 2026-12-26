#!/usr/bin/env bash
# 練習用の DB を動かし、各 .sh の出力を .out と比べる。UPDATE=1 で .out を書き直す
cd "$(dirname "$0")"
running=$(docker ps -q -f 'name=^db-lab$')
bash ../db-lab/run.sh up || exit 1
[ -f target/app.jar ] || mvn -B -q clean package || exit 1
fail=0
compare() {    # compare 出力のファイル 実際の出力
  if [ -n "$UPDATE" ]; then printf '%s\n' "$2" > "$1"
  else diff -u "$1" <(printf '%s\n' "$2") || fail=1; fi
}
for f in 0*/*.sh; do
  [ "$f" = 03/import.sh ] && continue    # 起動用のスクリプトの例。動かさない
  echo "-- $f"
  compare "${f%.sh}.out" "$(bash "$f")"
done

echo "-- exercise(はじめは、ジョブがない)"
bash exercise/check.sh > /dev/null && { echo "何も作っていないのに、通った"; fail=1; }
echo "-- exercise/answer"
rm -rf target/answer && mkdir -p target/answer && cp -R pom.xml src target/answer/
cp exercise/answer/PaymentJob.java target/answer/src/main/java/com/example/batch/
(cd target/answer && mvn -B -q clean package) || fail=1
compare exercise/check.out "$(ANSWER_APP=$PWD/target/answer/target/app.jar bash exercise/check.sh)"

[ -n "$running" ] || [ -n "$KEEP" ] || bash ../db-lab/run.sh stop > /dev/null
exit $fail
