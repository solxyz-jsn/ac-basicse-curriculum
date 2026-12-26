#!/usr/bin/env bash
cd "$(dirname "$0")" || exit 1
. ../lib.sh
start .
# 共有のリポジトリと、同僚(Suzuki)の手元を用意する
git clone -q --bare . ../origin.git
git remote add origin ../origin.git
git fetch -q
git clone -q ../origin.git ../suzuki
git -C ../suzuki config user.name Suzuki
git -C ../suzuki config user.email suzuki@example.com
git switch -q feature/remote-fee
( cd ../suzuki && git switch -q feature/remote-fee && echo '沖縄県を含む' >> remote-fee.md && save '沖縄県を対象に追加' && git push -q )
echo '# Suzuki が同じブランチに push した後の、共有リポジトリ'
run git --git-dir=../origin.git log --oneline -3 feature/remote-fee
echo '# それを知らずに rebase した'
tick
git rebase -q main
run git push --force-with-lease origin feature/remote-fee
run git push --force origin feature/remote-fee
run git --git-dir=../origin.git log --oneline -3 feature/remote-fee
