#!/usr/bin/env bash
# Main.java 以外のプログラムと、本文に書いた手順を確かめる
cd "$(dirname "$0")"
unset JAVA_TOOL_OPTIONS _JAVA_OPTIONS
work=$(mktemp -d); trap 'rm -rf "$work"' EXIT
fail=0
ng() { echo "NG: $1"; fail=1; }

java -Xmx256m -XX:+UseG1GC -Xlog:gc 01/Churn.java | grep -q 'Pause Young' || ng "01 GC のログが出ない"
java -Xmx256m -XX:+UseZGC -XX:+ZGenerational -Xlog:gc 01/Churn.java | grep -q '処理した量' || ng "01 ZGC で動かない"

java -Xmx64m -XX:+HeapDumpOnOutOfMemoryError -XX:HeapDumpPath="$work" -XX:+ExitOnOutOfMemoryError 02/Oom.java > "$work/oom.txt" 2>&1
[ $? = 3 ] || ng "02 終了コードが 3 ではない"
ls "$work"/*.hprof > /dev/null || ng "02 ヒープダンプがない"

java 03/Hang.java > "$work/hang.txt" & pid=$!
sleep 3
jcmd $pid Thread.print > "$work/dump.txt"
kill $pid; wait $pid 2> /dev/null
[ "$(java 03/Main.java "$work/dump.txt" | grep -c '^4 本  BLOCKED Hang.currentRate')" = 1 ] || ng "03 ダンプの集計が違う"

java -XX:StartFlightRecording=filename="$work/slow.jfr",settings=profile 04/Slow.java > /dev/null
jfr view hot-methods "$work/slow.jfr" | grep -q 'ArrayList.indexOf' || ng "04 重いメソッドが見えない"

java -Xmx64m -XX:+ExitOnOutOfMemoryError exercise/App.java > "$work/app.txt" 2>&1
[ $? = 3 ] || ng "exercise が落ちない"
java -Xmx64m -XX:+ExitOnOutOfMemoryError exercise/answer/App.java 2> /dev/null | grep -q '終わった要求: 6000 件、監査ログ 6000 件' || ng "exercise/answer が最後まで動かない"
exit $fail
