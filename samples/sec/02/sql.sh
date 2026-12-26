#!/usr/bin/env bash
# 検索の欄に、得意先名ではなく、SQL のかけらを入れる
. ../lib.sh

note "ふつうの検索"
call -G --data-urlencode "customer=青葉商事" $URL/bad/search
note "ほかの人の受注まで出る"
call -G --data-urlencode "customer=' OR '1'='1" $URL/bad/search
note "別の表の中身まで出る"
call -G --data-urlencode "customer=' UNION SELECT id, password_hash FROM sec_users --" $URL/bad/search
note "同じ文字を、値として渡すと、そういう名前の得意先を探すだけ"
call -G --data-urlencode "customer=' OR '1'='1" $URL/good/search

note "並べ替え"
call "$URL/good/list?sort=amount"
call -G --data-urlencode "sort=amount; DROP TABLE sec_orders" $URL/good/list
