#!/usr/bin/env bash
cd "$(dirname "$0")" || exit 1
. ../lib.sh
start .
echo '5000 円以上は送料無料' >> README.md
echo 'メモ' > memo.txt
run git status --short
run git add README.md
run git status --short
run git commit -m 'README に送料無料の条件を追記'
run git status --short
run git log --oneline -3
