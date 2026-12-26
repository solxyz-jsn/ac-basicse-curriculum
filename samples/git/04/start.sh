#!/usr/bin/env bash
# 2 つのブランチがある
#   fix/mixed      : 不具合の修正と、字下げの変更が 1 つのコミットに混ざっている
#   fix/two-topics : 不具合の修正と、表示文の変更が 1 つのコミットに混ざっている
. "$(dirname "$0")/../lib.sh"
new_repo "${1:-work}"

cat > ShippingFee.java <<'JAVA'
public class ShippingFee {
  static int of(int total) {
    if (total > 5000) {
      return 0;
    }
    return 500;
  }

  static int remote(int total) {
    if (total > 10000) {
      return 0;
    }
    return 1500;
  }

  static String label(int fee) {
    if (fee == 0) {
      return "無料";
    }
    return fee + "円";
  }
}
JAVA
save '送料の計算を追加'

git switch -q -c fix/mixed
perl -pi -e 's/^( +)/$1$1/; s/total > 5000/total >= 5000/' ShippingFee.java
save '修正'

git switch -q -c fix/two-topics main
perl -pi -e 's/total > 5000/total >= 5000/; s/"無料"/"送料無料"/' ShippingFee.java
save '修正'
git switch -q main
echo "練習用リポジトリを作りました: $PWD"
