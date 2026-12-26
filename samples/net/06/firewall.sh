#!/usr/bin/env bash
. "$(dirname "$0")/../lib.sh"
echo '# web のプロセスが止まっている'
break_lab 3
pc 'wget -T 2 -O- http://web/'
bash fix.sh > /dev/null
echo '# 途中の FW が通信を捨てている'
bash break.sh 2 > /dev/null
pc 'wget -T 2 -O- http://web/'
echo '# web 自身から見れば、正常に動いている'
web 'wget -q -O- http://localhost/'
