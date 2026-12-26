#!/usr/bin/env bash
cd "$(dirname "$0")" || exit 1
. ../lib.sh
start .
run git ls-files --eol
echo '# 改行を LF で保存するエディタで、1 行だけ直した'
printf 'fee=600\nfree.line=5000\nremote.fee=1500\n' > shipping.properties
run git diff --stat
run git diff --stat --ignore-space-at-eol
git restore shipping.properties
echo '# 改行コードの決まりを .gitattributes に書き、登録し直す'
echo '* text=auto' > .gitattributes
run git add --renormalize .
run git add .gitattributes
run git commit -m '改行コードを LF に統一'
echo '# もう一度、同じ 1 行を直す'
printf 'fee=600\nfree.line=5000\nremote.fee=1500\n' > shipping.properties
run git diff --stat
