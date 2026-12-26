#!/usr/bin/env bash
cd "$(dirname "$0")"; . ../lib.sh
# 使えるメモリーを決めて動かす。足りなければ OutOfMemoryError
try() {
  local r; r=$(JAVA_OPTS="$1" run "${@:2}")
  case "$r" in *OutOfMemoryError*) echo "× メモリーが足りない" ;; *) echo "$r" ;; esac
}
echo "# Excel 10 万行 × 10 列(メモリー ${EXCEL_MB:=128} MB)"
for w in XSSF SXSSF; do echo "$w"; echo "  $(try -Xmx${EXCEL_MB}m report.ExcelWrite $w 100000)"; done
echo "# 請求書の PDF 10,000 枚(メモリー ${PDF_MB:=64} MB)"
for w in 一つに 分けて; do echo "$w"; echo "  $(try -Xmx${PDF_MB}m report.Many $w 10000)"; done
