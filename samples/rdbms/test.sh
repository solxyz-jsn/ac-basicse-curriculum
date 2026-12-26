#!/usr/bin/env bash
cd "$(dirname "$0")"
. ../db-lab/compare.sh
running=$(docker ps -q -f 'name=^db-lab$')
bash ../db-lab/run.sh up || exit 1
docker cp -q exercise/setup.sql db-lab:/tmp/setup.sql
KEEP=1 compare_all 0*/*.sql 0*/*.steps exercise/answer.sql
fail=$?
[ -n "$running" ] || [ -n "$KEEP" ] || bash ../db-lab/run.sh stop > /dev/null
exit $fail
