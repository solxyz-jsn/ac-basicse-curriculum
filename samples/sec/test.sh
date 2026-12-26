#!/usr/bin/env bash
# 練習用の DB を動かし、各 .sh の出力を .out と比べる。UPDATE=1 で .out を書き直す
cd "$(dirname "$0")"
running=$(docker ps -q -f 'name=^db-lab$')
bash ../db-lab/run.sh up || exit 1
[ -f target/app.jar ] || mvn -B -q clean package || exit 1
fail=0
for script in 0*/*.sh; do
  out=${script%.sh}.out
  echo "-- $script"
  actual=$(cd "$(dirname "$script")" && bash "$(basename "$script")" 2>&1 | sed "s/localhost:${PORT:-18081}/localhost:8080/g")
  if [ -n "$UPDATE" ]; then printf '%s\n' "$actual" > "$out"
  else diff -u "$out" <(printf '%s\n' "$actual") || fail=1; fi
done
echo "-- exercise(はじめは、5 つとも破られる)"
result=$(bash exercise/check.sh) && { echo "直していないのに、通った"; fail=1; }
[ "$(echo "$result" | grep -c 破られた)" = 5 ] || { echo "$result"; fail=1; }
echo "-- exercise/answer"
bash exercise/check.sh answer || fail=1
[ -n "$running" ] || [ -n "$KEEP" ] || bash ../db-lab/run.sh stop > /dev/null
exit $fail
