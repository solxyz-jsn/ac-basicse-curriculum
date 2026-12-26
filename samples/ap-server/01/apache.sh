#!/usr/bin/env bash
cd "$(dirname "$0")"
. ../lib.sh
start_ap 1
start_web apache apache.conf
get "$URL/order/headers"
get "$URL/order/done"
get "$URL/order/slow"
stop_ap 1
get "$URL/order/list"
