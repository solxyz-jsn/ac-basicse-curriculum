#!/usr/bin/env bash
. "$(dirname "$0")/../lib.sh"
echo '# プロキシを通す'
pc 'http_proxy=http://proxy:3128 wget -q -S -O- http://web/'
echo '# 許可されていない宛先'
pc 'http_proxy=http://proxy:3128 wget -q -S -O- http://app:8080/orders'
echo '# 同じ宛先へ、プロキシを通さずに接続する'
pc 'http_proxy=http://proxy:3128 wget -Y off -q -S -O- http://app:8080/orders'
