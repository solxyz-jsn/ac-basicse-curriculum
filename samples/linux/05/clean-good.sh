#!/usr/bin/env bash
# 古いログを消す
set -euo pipefail
cd /var/log/odrer
rm -f ./*.log
echo "消しました"
