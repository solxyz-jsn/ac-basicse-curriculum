#!/usr/bin/env bash
# 練習用の DB を動かし、各レッスンのアプリの出力を run.out と比べる。UPDATE=1 で run.out を書き直す
cd "$(dirname "$0")"
running=$(docker ps -q -f 'name=^db-lab$')
bash ../db-lab/run.sh up || exit 1
[ -f 05/target/app.jar ] || mvn -B -q package || exit 1
fail=0
for n in 01 02 03 04 05; do
  echo "-- $n"
  actual=$(cd $n && java -Duser.language=ja -Dstdout.encoding=UTF-8 -jar target/app.jar 2>&1)
  if [ -n "$UPDATE" ]; then printf '%s\n' "$actual" > $n/run.out
  else diff -u $n/run.out <(printf '%s\n' "$actual") || fail=1; fi
done

echo "-- exercise(はじめは、テストが通らない)"
(cd exercise && mvn -B -q clean test > /dev/null 2>&1) && { echo "何も作っていないのに、テストが通った"; fail=1; }
echo "-- exercise/answer"
result=$(cd exercise/answer && mvn -B -q clean test 2>&1) || { echo "$result"; fail=1; }

[ -n "$running" ] || [ -n "$KEEP" ] || bash ../db-lab/run.sh stop > /dev/null
exit $fail
