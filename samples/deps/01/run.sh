#!/usr/bin/env bash
cd "$(dirname "$0")"
export LC_ALL=${LC_ALL:-en_US.UTF-8}
T=$(mktemp -d); trap 'rm -rf "$T"' EXIT
cp -R app "$T/app"
(cd "$T/app" && mvn -B -q clean package) > "$T/log" 2>&1 || { tail -20 "$T/log"; exit 1; }
echo "\$ node list.mjs target/bom.json"
node list.mjs "$T/app/target/bom.json"
echo
echo "\$ node list.mjs target/bom.json log4j"
node list.mjs "$T/app/target/bom.json" log4j
echo
echo "\$ node list.mjs target/bom.json jackson-core"
node list.mjs "$T/app/target/bom.json" jackson-core
