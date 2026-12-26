#!/usr/bin/env bash
cd "$(dirname "$0")"
export LC_ALL=${LC_ALL:-en_US.UTF-8}
. ./generator.sh
rm -rf work/app work/ts work/html
main=work/app/src/main/java

echo "# 1 Java の interface と入れ物を作る"
generate -c spring.yaml -i ../api/order.yaml -o work/gen
mkdir -p "$main"; cp -R work/gen/src/main/java/. "$main/"; rm -rf work/gen
cp project.xml work/app/pom.xml; cp OrderController.java "$main/com/example/order/"
(cd "$main" && find . -name '*.java' | sort | sed 's/^\.\//  /')

echo; echo "# 2 作られた interface の、メソッドの部分(OrderApi.java)"
awk '/@RequestMapping/ { on = 1 } on { print } on && /\);/ { exit }' "$main/com/example/order/api/OrderApi.java"

# コンパイルの失敗だけを抜き出す。長い引数の並びは … に縮める
build() { (cd work/app && JAVA_TOOL_OPTIONS='-Duser.language=ja -Duser.country=JP' mvn -B -q compile 2>&1) | grep 'ERROR.*java:\[' | sort -u | sed 's/^.*\/\([A-Za-z]*\.java\):\[\([0-9]*\),[0-9]*\]/\1 \2 行目:/; s/searchOrders(.*)を/searchOrders(…)を/'; }
echo; echo "# 3 人が書いた OrderController とつなぐ"
r=$(build); echo "${r:-コンパイルできた}"

echo; echo "# 4 仕様書で、検索に必須の条件 from を足して、作り直す"
sed 's/^      parameters:$/&@/' ../api/order.yaml | awk '/@$/ { sub(/@$/, ""); print; if (!done++) { print "        - name: from\n          in: query\n          required: true\n          description: この日以降\n          schema: { type: string, format: date }" } next } { print }' > work/changed.yaml
generate -c spring.yaml -i work/changed.yaml -o work/gen
cp -R work/gen/src/main/java/. "$main/"; rm -rf work/gen
build

echo; echo "# 5 画面の側(TypeScript)と、人が読む文書(HTML)も、同じ仕様書から"
generate -g typescript-fetch -i ../api/order.yaml -o work/ts
sed -n '/^export interface Order {/,/^}/p' work/ts/models/Order.ts | grep -v '\*'
generate -g html2 -i ../api/order.yaml -o work/html
ls work/html/*.html | sed 's/^work/  work/'
