#!/usr/bin/env bash
cd "$(dirname "$0")"
. ../lib.sh
note "PR を出した"
copy
flow ci.yml pull_request
echo
note "「5,000 円以上」を、まちがえて「5,000 円より大きい」にした PR"
copy; edit 's/amount >= 5_000/amount > 5_000/'
flow ci.yml pull_request
