#!/usr/bin/env bash
cd "$(dirname "$0")"
. ../lib.sh
note "1 問題のない PR"
copy; flow pipeline.yml pull_request
echo
note "2 セミコロンを忘れた"
copy; edit 's/return fee;/return fee/'; flow pipeline.yml pull_request
echo
note "3 計算をまちがえた"
copy; edit 's/fee += 500/fee += 50/'; flow pipeline.yml pull_request
echo
note "4 文字を == で比べた。テストは通る"
copy; edit 's/area.equals("離島")/area == "離島"/'; flow pipeline.yml pull_request
echo
note "5 main に取り込まれた"
copy; flow pipeline.yml push
