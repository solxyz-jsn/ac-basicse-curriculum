#!/usr/bin/env bash
# 各レッスンの .sh を動かし、.out と比べる。UPDATE=1 で書き直す
cd "$(dirname "$0")"
fail=0
one() {
  local out=$1; shift
  echo "-- $*"
  actual=$("$@" 2>&1)
  if [ -n "$UPDATE" ]; then printf '%s\n' "$actual" > "$out"
  else diff -u "$out" <(printf '%s\n' "$actual") || fail=1; fi
}
one 01/build.out bash 01/build.sh
one 02/up.out bash 02/up.sh
one 03/stop.out bash 03/stop.sh
one exercise/check.out bash exercise/check.sh
one exercise/answer/check.out bash exercise/check.sh answer
if command -v cfn-lint > /dev/null; then cfn-lint -r ap-northeast-1 -t 03/task.yaml || fail=1; fi
exit $fail
