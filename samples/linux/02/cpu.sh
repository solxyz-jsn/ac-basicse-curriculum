#!/usr/bin/env bash
. "$(dirname "$0")/../lib.sh"
# 毎回変わる
break_lab 3
quiet 'sleep 20'
ap 'top -b -n 1 | head -10'
ap 'ps -eo pid,user,pcpu,etime,args --sort=-pcpu | head -3'
ap 'systemctl is-active order'
