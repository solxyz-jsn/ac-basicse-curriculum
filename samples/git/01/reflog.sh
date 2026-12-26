#!/usr/bin/env bash
cd "$(dirname "$0")" || exit 1
. ../lib.sh
start .
run git reset --hard HEAD~1
run git log --oneline
run git reflog -2
run git reset --hard "HEAD@{1}"
run git log --oneline
