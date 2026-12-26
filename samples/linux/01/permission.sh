#!/usr/bin/env bash
. "$(dirname "$0")/../lib.sh"
ap 'id'
ap 'ls -l /opt/order/conf/order.conf'
echo '# sato は app グループに入っているので、読める'
ap 'head -2 /opt/order/conf/order.conf'
echo '# 書き込む権限はない'
ap 'echo "# memo" >> /opt/order/conf/order.conf'
echo '# tanaka は app グループに入っていないので、読めない'
ap 'sudo -u tanaka cat /opt/order/conf/order.conf'
ap 'namei -l /opt/order/conf/order.conf'
