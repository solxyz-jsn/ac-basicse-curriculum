#!/usr/bin/env bash
# 演習の元のコードが Java 8 の構文だけで書かれていることと、書き換えの例が同じ出力になることを確かめる
set -euo pipefail
cd "$(dirname "$0")"
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
javac --release 8 -Xlint:-options -d "$work" Main.java
diff -u expected.txt answer/expected.txt
