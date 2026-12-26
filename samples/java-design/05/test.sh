#!/usr/bin/env bash
# run.sh の出力を run.out と比べる。UPDATE=1 で書き直す
cd "$(dirname "$0")"
[ -f target/app.jar ] || mvn -B -q clean package || exit 1
if [ -n "$UPDATE" ]; then bash run.sh > run.out
else diff -u run.out <(bash run.sh); fi
