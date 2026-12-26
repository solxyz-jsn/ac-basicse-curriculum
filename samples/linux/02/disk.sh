#!/usr/bin/env bash
. "$(dirname "$0")/../lib.sh"
# 毎回変わる
break_lab 1
ap 'df -h /var/log/order'
ap 'sudo du -sh /var/log/order/* | sort -hr'
ap 'systemctl is-active order'
ap 'sudo journalctl -u order --no-pager -n 3'
