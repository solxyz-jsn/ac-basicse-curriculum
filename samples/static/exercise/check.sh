#!/usr/bin/env bash
cd "$(dirname "$0")"
. ../lib.sh
conf=checkstyle.xml; [ "$1" = answer ] && conf=answer/checkstyle.xml
mkdir -p "$TMP/x/src/main/java/com/example"
cp ../app/pom.xml "$TMP/x/"; cp "$conf" "$TMP/x/checkstyle.xml"; cp Bad.java Good.java "$TMP/x/src/main/java/com/example/"
(cd "$TMP/x" && mvn -B checkstyle:check) > "$TMP/log" 2>&1
found() { grep -o "$1.java:\[[0-9]*" "$TMP/log" | cut -d[ -f2 | sort -nu; }
[ -z "$(grep 'checkstyle.*violations\|BUILD SUCCESS\|You have' "$TMP/log")" ] && { grep ERROR "$TMP/log" | head -5; exit 1; }
found Bad > "$TMP/bad"
for n in $(grep -n '// 印' Bad.java | cut -d: -f1); do
  grep -qx "$n" "$TMP/bad" && echo "○ Bad.java の $n 行目を見つけた" || echo "× Bad.java の $n 行目を見つけていない"
done
extra=$(found Good | wc -l | tr -d ' ')
[ "$extra" = 0 ] && echo "○ Good.java では黙っている" || echo "× Good.java で $extra 行、まちがって指摘した"
