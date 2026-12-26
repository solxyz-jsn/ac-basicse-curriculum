#!/usr/bin/env bash
# 送っている途中のファイルを、受け取る側が読む。大きなファイルの代わりに、半分ずつ送る
cd "$(dirname "$0")"
. ../lib.sh

note "そのままの名前で送る。半分まで届いた所で、受け取る側が見に来た"
ap 'printf "A001,1000\nA002,2000\n" > in/orders.csv'
ap 'bash ~/receive.sh orders.csv'
ap 'printf "A003,3000\nA004,4000\n" >> in/orders.csv; wc -l < in/orders.csv'

note "仮の名前で送り、全部届いてから、名前を変える"
ap 'rm in/orders.csv; printf "A001,1000\nA002,2000\n" > in/orders.csv.tmp'
ap 'bash ~/receive.sh orders.csv'
ap 'printf "A003,3000\nA004,4000\n" >> in/orders.csv.tmp; mv in/orders.csv.tmp in/orders.csv'
ap 'bash ~/receive.sh orders.csv'
