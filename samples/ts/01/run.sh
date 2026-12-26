#!/usr/bin/env bash
cd "$(dirname "$0")"; . ../lib.sh
echo "# JavaScript は、動いてから間違える"
run total.js
echo; echo "# TypeScript は、動かす前に教える"
echo '$ npx tsc'; check total.ts
echo; echo "# 書かなくても、型は決まっている"
echo '$ npx tsc'; check infer.ts
