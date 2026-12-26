#!/usr/bin/env bash
cd "$(dirname "$0")" || exit 1
. ../lib.sh
start .
run git diff --stat main fix/mixed
run git diff -w main fix/mixed
