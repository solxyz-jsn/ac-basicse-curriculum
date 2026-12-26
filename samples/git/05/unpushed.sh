#!/usr/bin/env bash
cd "$(dirname "$0")" || exit 1
. ../lib.sh
start .
git clone -q --bare . ../origin.git
git remote add origin ../origin.git
git fetch -q
git branch -q -u origin/main
git clone -q ../origin.git ../suzuki
echo 'night.fee=300' >> shipping.properties
run git commit -am '夜間配送の料金を追加'
run git status -sb
echo '# 同僚の手元で最新を取り込む'
run git -C ../suzuki pull
echo '# push してから、もう一度取り込む'
run git push
run git -C ../suzuki pull -q
run git -C ../suzuki log --oneline
