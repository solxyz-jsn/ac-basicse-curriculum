#!/usr/bin/env bash
# 練習用サーバーを起動し、各レッスンのスクリプトの出力を .out と比べて、最後に片付ける
cd "$(dirname "$0")" || exit 1
trap 'docker compose down -t 1 > /dev/null 2>&1' EXIT
bash start.sh || { tail -20 work/start.log; exit 1; }
# ls -l の日時は、サーバーを作った日によって変わるので比べない
mask() { sed -E 's/[A-Z][a-z]{2} +[0-9]+ +([0-9]{2}:[0-9]{2}|[0-9]{4})/(日時)/'; }
fail=0
for script in 0*/*.sh; do
  out=${script%.sh}.out
  [ -f "$out" ] || continue
  bash "$script" > work/actual.txt 2>&1 || { echo "FAILED: linux/$script"; fail=1; }
  grep -q '^# 毎回変わる' "$script" && continue
  diff -u <(mask < "$out") <(mask < work/actual.txt) || { echo "FAILED: linux/$script"; fail=1; }
done
exit $fail
