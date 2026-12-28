#!/usr/bin/env bash
# Pinned.java を、OS のスレッド 2 本で動かす。JDK 24 で結果が変わったので、手元の JDK(25)と、JDK 21 のコンテナの両方で確かめる
set -euo pipefail
cd "$(dirname "$0")"
options="-Djdk.virtualThreadScheduler.parallelism=2 -Djdk.virtualThreadScheduler.maxPoolSize=2"

major=$(java -version 2>&1 | grep -m1 ' version "' | cut -d'"' -f2 | cut -d. -f1)
if [ "$major" -ge 24 ]; then expected=pinned-25.out; else expected=pinned-21.out; fi
java $options Pinned.java | diff -u "$expected" -

docker pull -q eclipse-temurin:21-jdk > /dev/null
docker run --rm -i eclipse-temurin:21-jdk sh -c "cat > Pinned.java && java $options Pinned.java" < Pinned.java | diff -u pinned-21.out -
