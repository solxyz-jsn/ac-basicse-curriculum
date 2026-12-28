#!/usr/bin/env bash
# 2 つのサービスを動かし、トレースのつながり方を trace.out と比べる(時間と番号は毎回変わるので、標準エラー出力に分けてある)
cd "$(dirname "$0")"
actual=$(mvn -q -B compile exec:java 2> /dev/null) || exit 1
if [ -n "$UPDATE" ]; then printf '%s\n' "$actual" > trace.out; else diff -u trace.out <(printf '%s\n' "$actual"); fi
