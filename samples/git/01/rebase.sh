#!/usr/bin/env bash
cd "$(dirname "$0")" || exit 1
. ../lib.sh
start .
run git switch feature/remote-fee
run git rebase main
run git log --oneline --graph
run git switch main
run git merge feature/remote-fee
run git log --oneline --graph
