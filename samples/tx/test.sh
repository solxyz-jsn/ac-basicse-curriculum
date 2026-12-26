#!/usr/bin/env bash
cd "$(dirname "$0")"
. ../db-lab/compare.sh
running=$(docker ps -q -f 'name=^db-lab$')
KEEP=1 compare_all 0*/*.sql 0*/*.steps
fail=$?

echo "-- 05(Spring の @Transactional)"
(cd 05 && mvn -B -q clean package) || exit 1
actual=$(java -Dstdout.encoding=UTF-8 -jar 05/target/app.jar 2>&1)
if [ -n "$UPDATE" ]; then printf '%s\n' "$actual" > 05/propagation.out
else diff -u 05/propagation.out <(printf '%s\n' "$actual") || fail=1; fi

[ -n "$running" ] || [ -n "$KEEP" ] || bash ../db-lab/run.sh stop > /dev/null
exit $fail
