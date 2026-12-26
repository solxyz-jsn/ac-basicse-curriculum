#!/usr/bin/env bash
cd "$(dirname "$0")"; . ../lib.sh
echo "# 1 どれか 1 つの形"; echo '$ npx tsc'; check state.ts; run state.ts
echo; echo "# 2 ばらばらの印"; echo '$ npx tsc'; check flags.ts
echo; echo "# 3 値の種類を足して、分岐を直し忘れた"; echo '$ npx tsc'; check status.ts
echo; echo "# 4 調べて絞る"; echo '$ npx tsc'; check narrow.ts; run narrow.ts
