#!/usr/bin/env bash
. "$(dirname "$0")/../lib.sh"
# 毎回変わる
quiet 'sudo -b -u app bash -c "exec 3> /var/log/order/trace.log; head -c 10M /dev/zero >&3; exec sleep 600" < /dev/null > /dev/null 2>&1; sleep 1'
ap 'df -h /var/log/order'
ap 'sudo rm /var/log/order/trace.log'
echo '# 消したのに、空きが増えない'
ap 'df -h /var/log/order'
ap 'sudo du -sh /var/log/order'
echo '# 消えたファイルを、まだ開いているプロセスを探す'
ap 'sudo find /proc/[0-9]*/fd -lname "*trace.log (deleted)" 2>/dev/null'
quiet 'sudo pkill -x sleep -u app; sudo systemctl restart order'
ap 'df -h /var/log/order'
