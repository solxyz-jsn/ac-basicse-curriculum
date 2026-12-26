#!/usr/bin/env bash
# レッスン 2 の .sh を、samples/linux の練習用サーバーで動かし、.out と比べる。UPDATE=1 で書き直す
cd "$(dirname "$0")"
running=$(docker ps -q -f 'label=com.docker.compose.project=linux')
bash ../linux/start.sh > /dev/null || exit 1
fail=0
for f in 02/partial.sh 02/send.sh; do
  echo "-- $f"
  actual=$(bash "$f")
  if [ -n "$UPDATE" ]; then printf '%s\n' "$actual" > "${f%.sh}.out"
  else diff -u "${f%.sh}.out" <(printf '%s\n' "$actual") || fail=1; fi
done
[ -n "$running" ] || [ -n "$KEEP" ] || (cd ../linux && docker compose down > /dev/null 2>&1)
exit $fail
