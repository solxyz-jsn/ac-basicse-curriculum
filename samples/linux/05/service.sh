#!/usr/bin/env bash
. "$(dirname "$0")/../lib.sh"
# 毎回変わる
ap 'systemctl is-active order; systemctl is-enabled order'
break_lab 2
ap 'systemctl status order --no-pager'
ap 'sudo journalctl -u order --no-pager -n 4'
