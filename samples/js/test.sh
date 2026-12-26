#!/usr/bin/env bash
# 各レッスンの画面を Chrome で動かし、結果を check.out と比べる。総合演習は、書く前と答えの例の両方を採点する
set -euo pipefail
cd "$(dirname "$0")"
for n in 01 02 03 04; do
  echo "-- $n"
  (cd "$n" && node check.mjs | diff -u check.out -)
done
echo "-- 03 計算の単体テスト"
(cd 03 && node --test tax.test.js > /dev/null)
echo "-- exercise"
(cd exercise && node check.mjs . | diff -u before.out - && node check.mjs answer | diff -u answer.out -)
