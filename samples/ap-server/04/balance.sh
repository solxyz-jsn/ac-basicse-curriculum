#!/usr/bin/env bash
cd "$(dirname "$0")"
. ../lib.sh
me() { for _ in $(seq "$1"); do get "$URL/order/me" | tail -n +2 | paste -sd ' ' -; done; }

note "1 順番に振り分ける。ログインは、それぞれの AP のメモリにある"
start_ap 1; start_ap 2
start_web nginx round.conf
get "$URL/order/login" | tail -1
me 4
echo
note "2 はじめに担当した AP に、送り続ける"
rm -f "$TMP/cookie"; start_web nginx sticky.conf
get "$URL/order/login" | tail -1
me 4
echo
note "3 担当していた AP が止まった"
owner=$(get "$URL/order/me" | sed -n 's/^ap\([12]\):.*/\1/p')
stop_ap "$owner"
me 2
echo
note "4 ログインを、両方から見える場所に置く(ここではフォルダ。本番では Redis や DB)"
stop_ap 1; stop_ap 2; mkdir "$TMP/shared"
start_ap 1 "$TMP/shared"; start_ap 2 "$TMP/shared"
rm -f "$TMP/cookie"; start_web nginx round.conf
get "$URL/order/login" | tail -1
me 4
stop_ap 1
note "  ap1 を止める"
me 2
