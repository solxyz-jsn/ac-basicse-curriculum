#!/usr/bin/env bash
# 答えの例のテストと、sales.csv を集計した出力を確かめる(はじめの状態は、mvn clean verify で確かめている)
set -euo pipefail
cd "$(dirname "$0")/answer"
mvn -B -q clean verify
java -cp target/classes sales.SalesReport ../sales.csv | diff -u expected.txt -
