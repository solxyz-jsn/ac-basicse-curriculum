#!/usr/bin/env bash
# 送料計算のリポジトリ。main と feature/remote-fee が枝分かれしている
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

git switch -q -c feature/remote-fee
echo '離島は送料を 1000 円加算する' > remote-fee.md
save '離島の加算の仕様を追加'
echo '対象の都道府県は別表で管理する' >> remote-fee.md
save '対象地域の決め方を追記'

git switch -q main
echo '# 送料計算' > README.md
save 'README を追加'
echo "練習用リポジトリを作りました: $PWD"
