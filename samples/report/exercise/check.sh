#!/usr/bin/env bash
cd "$(dirname "$0")"; here=$PWD; . ../lib.sh
src=$here/DeliveryNote.java; [ "$1" = answer ] && src=$here/answer/DeliveryNote.java
cd "$ROOT" && rm -rf target/ex && mkdir -p target/ex
javac -encoding UTF-8 -d target/ex -cp "target/classes:$(cat target/cp.txt)" "$src" "$here/Check.java" || exit 1
java -Djava.awt.headless=true -Dstdout.encoding=UTF-8 -cp "target/ex:target/classes:$(cat target/cp.txt)" report.Check 2>&1 | grep -v "Log4j API could not"
