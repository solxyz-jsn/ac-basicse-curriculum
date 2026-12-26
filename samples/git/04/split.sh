#!/usr/bin/env bash
cd "$(dirname "$0")" || exit 1
. ../lib.sh
start .
run git switch fix/two-topics
echo '# コミットだけを取り消す(変更したファイルはそのまま)'
run git reset main
echo '# 1 つ目のかたまりは y(入れる)、2 つ目は n(入れない)'
echo '$ git add -p'
printf 'y\nn\n' | git add -p > /dev/null 2>&1
echo
run git diff --cached -U0
run git commit -m '5000 円ちょうどで送料がかかる不具合を修正'
run git commit -am '送料 0 円の表示を「送料無料」に変更'
run git log --oneline --stat main..
