#!/usr/bin/env bash
cd "$(dirname "$0")"
. ../lib.sh
note "直す前"
inspect OrderService.java
echo
note "直した後"
inspect ../app/src/main/java/com/example/OrderService.java
