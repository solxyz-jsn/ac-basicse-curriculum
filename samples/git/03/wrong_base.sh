#!/usr/bin/env bash
cd "$(dirname "$0")" || exit 1
. ../lib.sh
start .
echo '# 開発中の develop から hotfix を作ってしまった'
run git switch -c hotfix/1.0.1 develop
sed -i.bak 's/total > 5000/total >= 5000/' ShippingFee.java && rm ShippingFee.java.bak
run git commit -am '5000 円ちょうどで送料がかかる不具合を修正'
echo '# 本番(v1.0.0)との差分を調べる'
run git log --oneline v1.0.0..hotfix/1.0.1
