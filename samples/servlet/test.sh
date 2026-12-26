#!/usr/bin/env bash
# 各レッスンの .sh を動かし、.out と比べる。UPDATE=1 で .out を書き直す
# セッション ID は毎回変わるので、出てきた順に ID-1、ID-2 と置き換える
cd "$(dirname "$0")"
[ -d target/lib ] || mvn -B -q package || exit 1
fail=0
normalize() {
  sed "s/localhost:${PORT:-18080}/localhost:8080/g" | awk '{
    while (match($0, /[0-9A-F]{32}/) || match($0, /[0-9A-F][0-9A-F][0-9A-F][0-9A-F][0-9A-F][0-9A-F][0-9A-F][0-9A-F][0-9A-F][0-9A-F][0-9A-F][0-9A-F][0-9A-F][0-9A-F][0-9A-F][0-9A-F][0-9A-F][0-9A-F][0-9A-F][0-9A-F][0-9A-F][0-9A-F][0-9A-F][0-9A-F][0-9A-F][0-9A-F][0-9A-F][0-9A-F][0-9A-F][0-9A-F][0-9A-F][0-9A-F]/)) {
      id = substr($0, RSTART, 32)
      if (!(id in ids)) ids[id] = "ID-" ++n
      $0 = substr($0, 1, RSTART - 1) ids[id] substr($0, RSTART + 32)
    }
    print
  }'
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

HERE=$PWD
grade() (
  cd "exercise/$1"
  CP="$HERE/target/lib/*"
  . "$HERE/lib.sh"
  start_app
  java -Dstdout.encoding=UTF-8 "$HERE/exercise/Check.java"
)
echo "-- exercise"
grade . | grep -q '10 件が NG' || { echo "はじめの状態が、10 件とも NG になっていない"; fail=1; }
grade answer | tee /dev/stderr | grep -q 'すべて OK' || { echo "解答例が通らない"; fail=1; }
exit $fail
