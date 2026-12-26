#!/usr/bin/env bash
cd "$(dirname "$0")" || exit 1
. ../lib.sh
start .
mkdir -p logs/batch
run git status --short
touch logs/batch/.gitkeep
run git status --short -uall
