#!/usr/bin/env bash
cd "$(dirname "$0")"
. ../lib.sh
# 決まりを、このレッスンのものに替えて、Checkstyle だけを動かす
cp -R "$ROOT/app" "$TMP/app"; rm -rf "$TMP/app/target"
cp checkstyle.xml "$TMP/app/"; cp OrderController.java "$TMP/app/src/main/java/com/example/"
cd "$TMP/app"
JAVA_TOOL_OPTIONS='-Duser.language=ja -Duser.country=JP' mvn -B compile checkstyle:check > "$TMP/log" 2>&1
echo "終了コード $?"
grep '^\[WARN.*\.java' "$TMP/log" | sed -E 's/^\[WARN[A-Z]*\] +//; s#^.*/com/example/##'
