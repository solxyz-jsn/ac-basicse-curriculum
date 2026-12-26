#!/usr/bin/env bash
. "$(dirname "$0")/../lib.sh"
echo '# pc の /etc/hosts に、web の古い IP アドレスが残っている'
break_lab 1
pc 'nslookup -type=a web | tail -2'
pc 'grep web /etc/hosts'
pc 'wget -T 2 -O- http://web/'
