#!/usr/bin/env bash
. "$(dirname "$0")/../lib.sh"
# 毎回変わる
quiet 'sleep 5'
ap 'uptime'
ap 'ps -ef | grep "[o]rder"'
ap 'top -b -n 1 | head -12'
ap 'free -h'
ap 'df -h /var/log/order'
