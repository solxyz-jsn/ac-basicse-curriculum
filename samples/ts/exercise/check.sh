#!/usr/bin/env bash
cd "$(dirname "$0")"; . ../lib.sh
[ "$1" = answer ] && cd answer
[ -f stock.ts ] || { echo "stock.ts がない"; exit 1; }
[ -f stock-types.ts ] || node "$ROOT/samples/ts/03/types.mjs" "$ROOT/samples/openapi/exercise/answer/stock.yaml" > stock-types.ts
OPTIONS='"noUncheckedIndexedAccess": true, "noImplicitReturns": true' check stock.ts
grep -nE '\bany\b|\bas [A-Z]' stock.ts && echo "× any か as が残っている"
cat > .try.ts <<'EOF'
import { lastUpdated, shortage, statusLabel, totalQuantity } from './stock.ts'
const s = { code: 'P00001', quantity: -3, status: 'DISCONTINUED', updatedAt: '2026-12-01T09:05:00+09:00' } as const
const ok = (b: boolean, t: string) => console.log((b ? '○ ' : '× ') + t)
ok(totalQuantity([s, s]) === -6, '合計')
ok(statusLabel(s.status) === '販売終了', '販売終了の表示')
ok(!lastUpdated([]), '0 件でも止まらない')
ok(shortage(s, 2) && !shortage(s, 10), '足りないかの判定')
EOF
node --disable-warning=ExperimentalWarning .try.ts; rm -f .try.ts
