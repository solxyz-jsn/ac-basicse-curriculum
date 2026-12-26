#!/usr/bin/env bash
# レッスン 04 の手順を確かめる。社内リポジトリ役のサーバーだけからビルドでき、
# Maven Central へは直接取りに行かないことを検査する
set -euo pipefail
cd "$(dirname "$0")"
mvn -B -q -Dmaven.repo.local="$PWD/work/repo" package
jwebserver -p 18081 -d "$PWD/work/repo" > /dev/null 2>&1 &
server=$!
local_repo=$(mktemp -d)
trap 'kill $server; rm -rf "$local_repo"' EXIT
for _ in 1 2 3 4 5 6 7 8 9 10; do
  curl -sf -o /dev/null http://localhost:18081/ && break
  sleep 0.5
done
log=$(mvn -B -s settings.xml -Dmaven.repo.local="$local_repo" package)
grep -q 'Downloaded from internal' <<< "$log"
if grep -q 'from central' <<< "$log"; then
  echo "Maven Central へ直接取りに行った"; exit 1
fi
grep -q 'BUILD SUCCESS' <<< "$log"
