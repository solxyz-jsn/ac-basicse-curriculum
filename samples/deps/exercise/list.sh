#!/usr/bin/env bash
cd "$(dirname "$0")"
T=$(mktemp -d); trap 'rm -rf "$T"' EXIT
cp ../04/eol.csv ../04/Main.java system.csv "$T/"; cd "$T" && java -Dstdout.encoding=UTF-8 Main.java
