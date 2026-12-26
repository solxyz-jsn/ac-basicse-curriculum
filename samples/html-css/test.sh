#!/usr/bin/env bash
# 各レッスンのページを Chrome で動かし、結果を check.out と比べる。総合演習は、元のページと答えの例の両方を採点する
set -euo pipefail
cd "$(dirname "$0")"
for n in 01 02 03 04; do
  echo "-- $n"
  (cd "$n" && node check.mjs | diff -u check.out -)
done
echo "-- exercise"
(cd exercise && node check.mjs index.html | diff -u before.out - && node check.mjs answer/index.html | diff -u answer.out -)
