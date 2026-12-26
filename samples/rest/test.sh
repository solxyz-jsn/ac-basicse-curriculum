#!/usr/bin/env bash
# 各レッスンの .sh を動かし、.out と比べる。UPDATE=1 で .out を書き直す
cd "$(dirname "$0")"
[ -f target/app.jar ] || mvn -B -q package || exit 1
fail=0
for script in 0*/*.sh; do
  out=${script%.sh}.out
  echo "-- $script"
  actual=$(cd "$(dirname "$script")" && bash "$(basename "$script")" 2>&1 | sed "s/localhost:${PORT:-18081}/localhost:8080/g")
  if [ -n "$UPDATE" ]; then printf '%s\n' "$actual" > "$out"
  else diff -u "$out" <(printf '%s\n' "$actual") || fail=1; fi
done
exit $fail
