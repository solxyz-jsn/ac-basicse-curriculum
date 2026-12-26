#!/usr/bin/env bash
. "$(dirname "$0")/../lib.sh"
dir=/var/log/order
ap 'wc -l app-20261218.log'
ap 'grep -c ERROR app-20261218.log'
echo '# 分ごとに数える'
ap 'grep ERROR app-20261218.log | cut -c1-16 | sort | uniq -c'
echo '# 最初の 1 件と、その後ろの 3 行'
ap 'grep -m1 -A3 "登録できません" app-20261218.log'
