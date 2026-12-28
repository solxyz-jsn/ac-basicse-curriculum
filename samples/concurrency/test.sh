#!/usr/bin/env bash
# Main.java 以外のプログラムを確かめる(Main.java は scripts/test-samples.sh が動かす)
cd "$(dirname "$0")"
# 2 本のスレッドの出力の順は決まらないので、並べ替えて比べる
diff <(sort <<'OUT'
大阪の鍵が、1 秒待っても取れない
東京の鍵が、1 秒待っても取れない
終わりました
OUT
) <(java 01/TryLock.java | sort) || exit 1
