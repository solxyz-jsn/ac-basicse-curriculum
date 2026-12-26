#!/usr/bin/env bash
cd "$(dirname "$0")" || exit 1
. ../lib.sh
start .
echo '# 本番(main)から hotfix を作って直す'
run git switch -c hotfix/1.0.1 main
sed -i.bak 's/total > 5000/total >= 5000/' ShippingFee.java && rm ShippingFee.java.bak
run git commit -am '5000 円ちょうどで送料がかかる不具合を修正'
run git switch main
run git merge --no-ff --no-edit hotfix/1.0.1
git tag v1.0.1
echo '# 本番にあって develop にない変更を調べる'
run git log --oneline --no-merges develop..main
echo '# develop にも取り込む'
run git switch develop
run git merge --no-edit main
run git log --oneline --no-merges develop..main
run git log --oneline --graph
