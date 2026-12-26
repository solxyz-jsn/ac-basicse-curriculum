#!/usr/bin/env bash
# main と feature/free-line が、同じ行を別々に変えている
. "$(dirname "$0")/../lib.sh"
new_repo "${1:-work}"

cat > ShippingFee.java <<'JAVA'
public class ShippingFee {
    static int of(int total) {
        return total >= 5000 ? 0 : 500;
    }
}
JAVA
save '送料の計算を追加'

git switch -q -c feature/free-line
sed -i.bak 's/5000/3000/' ShippingFee.java && rm ShippingFee.java.bak
save '送料無料の条件を 3000 円以上に変更'

git switch -q main
sed -i.bak 's/: 500;/: 600;/' ShippingFee.java && rm ShippingFee.java.bak
save '送料を 600 円に値上げ'
echo "練習用リポジトリを作りました: $PWD"
