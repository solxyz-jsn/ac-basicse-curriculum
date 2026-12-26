#!/usr/bin/env bash
cd "$(dirname "$0")" || exit 1
. ../lib.sh
start .
git checkout -q -b rename HEAD
sed -i.bak 's/int of(/int calc(/' ShippingFee.java && rm ShippingFee.java.bak
save 'メソッド名を calc に変更'
git checkout -q -b new-caller main
cat > Order.java <<'JAVA'
public class Order {
    int total = 4000;

    int payment() {
        return total + ShippingFee.of(total);
    }
}
JAVA
save '支払額の計算を追加'
run git merge --no-edit rename
run git status --short
run javac -J-Duser.language=en -d ../out Order.java ShippingFee.java
