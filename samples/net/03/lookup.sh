#!/usr/bin/env bash
. "$(dirname "$0")/../lib.sh"
pc 'nslookup -type=a web'
echo '# 名前を打ち間違えたとき'
pc 'nslookup -type=a wbe'
pc 'wget -T 2 -O- http://wbe/'
