#!/usr/bin/env bash
# main は本番(v1.0.0)、develop は次の版の開発中
. "$(dirname "$0")/../lib.sh"
new_repo "${1:-work}"

cat > ShippingFee.java <<'JAVA'
public class ShippingFee {
    static int of(int total) {
        return total > 5000 ? 0 : 500;
    }
}
JAVA
save '送料の計算を追加'
git tag v1.0.0

git switch -q -c develop
echo '会員ランクで送料を割り引く(開発中)' > member-rank.md
save '会員ランクの割引を追加(開発中)'
git switch -q main
echo "練習用リポジトリを作りました: $PWD"
