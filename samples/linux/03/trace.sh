#!/usr/bin/env bash
. "$(dirname "$0")/../lib.sh"
dir=/var/log/order
echo '# 同じ要求の行を集める'
ap 'grep req-01589 app-20261218.log'
echo '# 14:27 から 14:33 までを取り出し、ふだんから出ている行を除く'
ap "awk '\$2 >= \"14:27\" && \$2 < \"14:33\"' app-20261218.log | grep -v -e OrderController -e 登録しました"
echo '# 集計がいつ終わったか'
ap 'grep MonthlyReport app-20261218.log'
