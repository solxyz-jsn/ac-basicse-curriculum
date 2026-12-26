#!/usr/bin/env bash
# 各構文が使える最低のバージョンを、javac --release で確かめる。
# そのバージョンではコンパイルでき、1 つ前ではエラーになることを見る。
set -euo pipefail
cd "$(dirname "$0")"
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT

compiles() {  # compiles バージョン コード
  printf '%s\n' "$2" > "$work/T.java"
  javac --release "$1" -d "$work" "$work/T.java" > /dev/null 2>&1
}

check() {  # check 名前 バージョン コード
  compiles "$2" "$3" || { echo "FAILED: $1 は Java $2 でコンパイルできない"; exit 1; }
  if [ "$2" -gt 8 ] && compiles "$(($2 - 1))" "$3"; then
    echo "FAILED: $1 は Java $(($2 - 1)) でもコンパイルできる"; exit 1
  fi
  echo "$1: Java $2 から"
}

{
  check "ラムダ、Stream、Optional" 8 'class T { long n = java.util.stream.Stream.of(1).map(i -> i + 1).count(); java.util.Optional<String> o; }'
  check "List.of" 9 'class T { Object o = java.util.List.of(1); }'
  check "var" 10 'class T { void m() { var x = 1; } }'
  check "switch 式" 14 'class T { int m(int i) { return switch (i) { case 1 -> 2; default -> 3; }; } }'
  check "テキストブロック" 15 'class T { String s = """
    a
    """; }'
  check "record" 16 'record T(int a) {}'
  check "instanceof のパターン" 16 'class T { boolean m(Object o) { return o instanceof String s && s.isEmpty(); } }'
  check "Stream.toList()" 16 'class T { Object o = java.util.stream.Stream.of(1).toList(); }'
  check "sealed" 17 'sealed interface T permits A {} final class A implements T {}'
  check "switch のパターンマッチ" 21 'class T { int m(Object o) { return switch (o) { case String s -> 1; default -> 2; }; } }'
  check "仮想スレッド" 21 'class T { Object o = java.util.concurrent.Executors.newVirtualThreadPerTaskExecutor(); }'
} > "$work/out"
cat "$work/out"
diff -u versions.out "$work/out"
