#!/usr/bin/env bash
cd "$(dirname "$0")" || exit 1
. ../lib.sh
start .
run git log --oneline --graph --all
run git merge feature/remote-fee
run git log --oneline --graph
