#!/usr/bin/env bash
cd "$(dirname "$0")"
T=$(mktemp -d)
java -Dstdout.encoding=UTF-8 App.java > "$T/log" 2>&1 & pid=$!
trap 'kill $pid; wait $pid 2> /dev/null; rm -rf "$T"' EXIT
for _ in $(seq 100); do grep -q 起動した "$T/log" && break; sleep 0.1; done
echo '$ node drift.mjs'
node drift.mjs; echo "終了コード $?"
