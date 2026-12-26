#!/usr/bin/env bash
# 練習環境を起動し、各レッスンのスクリプトの出力を .out と比べて、最後に片付ける
cd "$(dirname "$0")" || exit 1
trap 'docker compose down -t 1 > /dev/null 2>&1' EXIT
bash fix.sh > /dev/null || exit 1
fail=0
for script in [0-9]*/*.sh; do
  diff -u "${script%.sh}.out" <(bash "$script" 2>&1) || { echo "FAILED: net/$script"; fail=1; }
done
exit $fail
