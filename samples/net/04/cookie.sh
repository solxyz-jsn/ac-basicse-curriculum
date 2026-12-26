#!/usr/bin/env bash
. "$(dirname "$0")/../lib.sh"
pc 'wget -q -S -O- http://web/mypage'
pc 'wget -q -S -O- --post-data user=sato http://web/login'
pc 'wget -q -S -O- --header "Cookie: SESSION=abc123" http://web/mypage'
