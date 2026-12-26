#!/usr/bin/env bash
# 各レッスンの .sh を動かし、.out と比べる。UPDATE=1 で .out を書き直す
# 問い合わせ番号(UUID)と、一時的なポートは、毎回変わるのでそろえる
cd "$(dirname "$0")"
[ -f 07/target/app.jar ] || mvn -B -q package || exit 1
fail=0
normalize() {
  sed -E "s/localhost:${PORT:-18081}/localhost:8080/g; s/[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}/7b0c…(毎回変わる)/g; s/\"timestamp\":\"[^\"]*\"/\"timestamp\":\"…\"/"
}
for script in 0*/*.sh; do
  out=${script%.sh}.out
  echo "-- $script"
  actual=$(cd "$(dirname "$script")" && bash "$(basename "$script")" 2>&1 | normalize)
  if [ -n "$UPDATE" ]; then
    printf '%s\n' "$actual" > "$out"
  else
    diff -u "$out" <(printf '%s\n' "$actual") || fail=1
  fi
done

echo "-- exercise(はじめは、テストが通らない)"
(cd exercise && mvn -B -q clean test > /dev/null 2>&1) && { echo "何も作っていないのに、テストが通った"; fail=1; }
exit $fail
