#!/usr/bin/env bash
# はじめの設定と、LEVEL=DEBUG の違い
cd "$(dirname "$0")"
run() { java -Dstdout.encoding=UTF-8 -Dfile.encoding=UTF-8 -jar target/app.jar 2>&1; }
run
echo
echo "# LEVEL=DEBUG(はじめの 5 行)"
LEVEL=DEBUG run | head -5
