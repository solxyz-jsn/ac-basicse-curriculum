#!/usr/bin/env bash
# 改行コードが CRLF のファイルを、そのまま Git に取り込んだ状態
. "$(dirname "$0")/../lib.sh"
new_repo "${1:-work}"

printf 'fee=500\r\nfree.line=5000\r\nremote.fee=1500\r\n' > shipping.properties
save 'SVN から移行'
echo "練習用リポジトリを作りました: $PWD"
