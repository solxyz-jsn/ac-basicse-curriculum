#!/usr/bin/env bash
. "$(dirname "$0")/../lib.sh"
echo '# 書き込みをするのは sudo の外側にいる sato のシェルなので、失敗する'
ap 'sudo echo "# memo" >> /opt/order/conf/order.conf'
echo '# tee を root で動かせば、書き込める'
ap 'echo "# memo" | sudo tee -a /opt/order/conf/order.conf'
quiet 'sudo sed -i "/^# memo/d" /opt/order/conf/order.conf'
