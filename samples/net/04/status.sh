#!/usr/bin/env bash
. "$(dirname "$0")/../lib.sh"
pc 'wget -q -S -O- http://web/orders'
pc 'wget -q -S -O- http://web/old'
pc 'wget -q -S -O- http://web/nothing'
echo '# AP サーバーが止まっているとき'
break_lab 4
pc 'wget -q -S -O- http://web/orders'
pc 'wget -q -O- http://web/'
