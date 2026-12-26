#!/usr/bin/env bash
. "$(dirname "$0")/../lib.sh"
echo '# 控えを取る'
ap 'sudo cp -p /opt/order/conf/order.conf /opt/order/conf/order.conf.20261219'
# vi に「/INTERVAL → Enter → A → Backspace → 10 → Esc → :wq」と打つ
printf '/INTERVAL=\rA\b10\033:wq\r' | ssh -F work/ssh_config -tt ap01 'sudo vi /opt/order/conf/order.conf' > /dev/null 2>&1
echo '# vi で INTERVAL を 5 から 10 に変えて保存した後、控えと比べる'
ap 'sudo diff /opt/order/conf/order.conf.20261219 /opt/order/conf/order.conf'
ap 'ls -l /opt/order/conf'
echo '# 元に戻す'
ap 'sudo cp -p /opt/order/conf/order.conf.20261219 /opt/order/conf/order.conf'
quiet 'sudo rm /opt/order/conf/order.conf.20261219'
