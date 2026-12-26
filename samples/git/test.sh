#!/usr/bin/env bash
# 各レッスンのスクリプトを動かし、出力を同じ名前の .out と比べる
cd "$(dirname "$0")" || exit 1
fail=0
for script in [0-9]*/*.sh; do
  [ "$(basename "$script")" = start.sh ] && continue
  diff -u "${script%.sh}.out" <(bash "$script" 2>&1) || { echo "FAILED: git/$script"; fail=1; }
done
exit $fail
