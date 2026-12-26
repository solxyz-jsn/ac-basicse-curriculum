#!/usr/bin/env bash
. "$(dirname "$0")/../lib.sh"
scp -q -F work/ssh_config 05/show-env.sh ap01:
quiet 'chmod 755 show-env.sh'
echo '# 手で動かす'
ap 'bash -lc ./show-env.sh'
echo '# cron で動かす'
quiet 'echo "* * * * * ./show-env.sh > cron.txt 2>&1" | crontab -; for i in $(seq 75); do [ -s cron.txt ] && break; sleep 1; done'
ap 'crontab -l'
ap 'cat cron.txt'
echo '# systemd で動かす'
ap 'sudo systemd-run --quiet --wait --pipe --uid=sato /bin/bash /home/sato/show-env.sh'
quiet 'crontab -r; rm show-env.sh cron.txt'
