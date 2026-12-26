#!/usr/bin/env bash
cd "$(dirname "$0")" || exit 1
. ../lib.sh
start .
run git merge feature/free-line
run git status --short
run cat ShippingFee.java
