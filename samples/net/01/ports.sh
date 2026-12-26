#!/usr/bin/env bash
. "$(dirname "$0")/../lib.sh"
web 'netstat -tln | grep -v 127.0.0.11'
pc 'nc -vz -w 2 web 80'
echo '# 待ち受けていないポート'
pc 'wget -T 2 -O- http://web:8081/'
echo '# 途中で通信が捨てられているとき'
break_lab 2
pc 'wget -T 2 -O- http://web/'
