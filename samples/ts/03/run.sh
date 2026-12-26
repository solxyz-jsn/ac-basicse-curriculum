#!/usr/bin/env bash
cd "$(dirname "$0")"; . ../lib.sh
echo '$ node types.mjs ../../openapi/api/order.yaml > order-types.ts'
node types.mjs ../../openapi/api/order.yaml > order-types.ts
echo '$ npx tsc'; check main.ts
run main.ts
echo; echo "# 仕様書が次の版に変わり、型を作り直した"
cp order-types.ts keep.txt
echo '$ node types.mjs ../../openapi/02/next.yaml > order-types.ts'
node types.mjs ../../openapi/02/next.yaml > order-types.ts
echo '$ npx tsc'; check main.ts
mv keep.txt order-types.ts
