#!/usr/bin/env bash
# 佐藤(sato)としてログインしている。A002 は、田中の受注
. ../lib.sh

note "自分のものではない受注"
call -H 'X-User: sato' $URL/bad/orders/A002
call -H 'X-User: sato' $URL/good/orders/A002
call -H 'X-User: sato' $URL/good/orders/A001

note "公開していないファイル"
call "$URL/bad/reports?name=202612.txt"
call "$URL/bad/reports?name=../db-password.txt"
call "$URL/good/reports?name=../db-password.txt"

note "上限を確かめるシステムが止まっている"
call "$URL/bad/approve?amount=9999999"
call "$URL/good/approve?amount=9999999" | sed 's/番号 [0-9a-f]*/番号 1a2b3c4d/'
log | sed 's/\[[0-9a-f]\{8\}\]/[1a2b3c4d]/' | grep -v '^    \[アプリ\] java\|^    \[アプリ\] 	'
