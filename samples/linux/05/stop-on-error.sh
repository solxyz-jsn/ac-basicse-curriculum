#!/usr/bin/env bash
. "$(dirname "$0")/../lib.sh"
scp -q -F work/ssh_config 05/clean-bad.sh 05/clean-good.sh ap01:
quiet 'mkdir -p ~/report; mv clean-*.sh ~/report; cd ~/report; touch daily.log monthly.log'
echo '# cd に失敗しても続きが動き、今いる場所のファイルが消える'
ap 'cd ~/report; ls; bash clean-bad.sh; echo "終了コード $?"; ls'
quiet 'cd ~/report; touch daily.log monthly.log'
echo '# set -euo pipefail があると、失敗したところで止まる'
ap 'cd ~/report; bash clean-good.sh; echo "終了コード $?"; ls'
quiet 'rm -r ~/report'
