#!/usr/bin/env bash
cd "$(dirname "$0")" || exit 1
. ../lib.sh
start .
git merge feature/free-line > /dev/null
echo '# 両方の変更を生かした形に書き直す'
cat > ShippingFee.java <<'JAVA'
public class ShippingFee {
    static int of(int total) {
        return total >= 3000 ? 0 : 600;
    }
}
JAVA
run git diff --check
run git add ShippingFee.java
run git commit --no-edit
run git log --oneline --graph
run git diff HEAD~1 HEAD
