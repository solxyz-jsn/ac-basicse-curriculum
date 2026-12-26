#!/usr/bin/env bash
# sftp で送る。仮の名前で置き、名前を変える。失敗したら、0 以外で終わる
cd "$(dirname "$0")"
. ../lib.sh

note "送る手順のファイル(send.batch)"
cat send.batch
echo
note "送る"
echo '$ sftp -b send.batch ap01'
sftp "${SSH_OPT[@]}" -b send.batch ap01 2>&1 | tr -d '\r' | grep -v '^Warning'
echo "終了コード ${PIPESTATUS[0]}"
echo
ap 'ls in; cat in/orders-20261208.csv'

note "置く先のフォルダがない"
echo '$ sftp -b bad.batch ap01'
sftp "${SSH_OPT[@]}" -b bad.batch ap01 2>&1 | tr -d '\r' | grep -v '^Warning'
echo "終了コード ${PIPESTATUS[0]}"
