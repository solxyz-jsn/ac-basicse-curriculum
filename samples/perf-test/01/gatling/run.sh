#!/usr/bin/env bash
# App.java を起動し、Gatling で負荷をかける。目標に届かないので、必ず失敗(BUILD FAILURE)で終わる
cd "$(dirname "$0")"
java -Dstdout.encoding=UTF-8 ../App.java & app=$!
trap 'kill $app 2> /dev/null' EXIT
for _ in $(seq 60); do curl -s -o /dev/null http://127.0.0.1:18098/ && break; sleep 0.2; done
mkdir -p target
mvn -B gatling:test > target/gatling.log 2>&1; code=$?
grep -E '^\[(OK|KO)\]' target/gatling.log | sed 's/ (actual .*//'
echo "mvn の終了コード: $code"
