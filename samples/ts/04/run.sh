#!/usr/bin/env bash
cd "$(dirname "$0")"; . ../lib.sh
echo '# "strict": false'; OPTIONS='"strict": false' check sample.ts
echo; echo '# "strict": true'; check sample.ts
echo; echo '# strict に加えて、noUncheckedIndexedAccess、noUnusedLocals、noImplicitReturns'
OPTIONS='"noUncheckedIndexedAccess": true, "noUnusedLocals": true, "noImplicitReturns": true' check sample.ts
