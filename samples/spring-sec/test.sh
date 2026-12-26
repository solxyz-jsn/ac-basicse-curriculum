#!/usr/bin/env bash
# 各レッスンの .sh を動かし、.out と比べる。UPDATE=1 で .out を書き直す
# セッション ID とトークンは毎回変わるので、出てきた順に ID-1、TOKEN-1 … とそろえる
cd "$(dirname "$0")"
[ -f 05/app/target/app.jar ] || mvn -B -q package || exit 1
fail=0
normalize() {
  python3 -c '
import re, sys
text = sys.stdin.read().replace("localhost:'"${PORT:-18081}"'", "localhost:8080")
seen = {}
def name(kind):
    def sub(m):
        key = (kind, m.group(2))
        if key not in seen:
            seen[key] = "%s-%d" % (kind, sum(1 for k in seen if k[0] == kind) + 1)
        return m.group(1) + seen[key]
    return sub
text = re.sub(r"(JSESSIONID=)([0-9A-F]{32})", name("ID"), text)
text = re.sub(r"\"timestamp\":\"[^\"]*\"", "\"timestamp\":\"…\"", text)
text = re.sub(r"(_csrf=)([\w-]{60,})", name("TOKEN"), text)
for p in ["state", "nonce", "code", "code_challenge"]:
    text = re.sub(r"([?&]" + p + r"=)([\w%.-]{20,})", name(p.upper()), text)
sys.stdout.write(text)'
}
for script in 0*/*.sh; do
  out=${script%.sh}.out
  echo "-- $script"
  actual=$(cd "$(dirname "$script")" && bash "$(basename "$script")" 2>&1 | normalize)
  if [ -n "$UPDATE" ]; then printf '%s\n' "$actual" > "$out"
  else diff -u "$out" <(printf '%s\n' "$actual") || fail=1; fi
done

echo "-- exercise(はじめは、テストが通らない)"
(cd exercise && mvn -B -q clean test > /dev/null 2>&1) && { echo "何も直していないのに、テストが通った"; fail=1; }
echo "-- exercise/answer"
result=$(cd exercise/answer && mvn -B -q clean test 2>&1) || { echo "$result"; fail=1; }
exit $fail
