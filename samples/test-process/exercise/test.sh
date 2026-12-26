#!/usr/bin/env bash
# 答えの例のケースで、不具合をすべて見つけられることを確かめる
cd "$(dirname "$0")"
java Main.java answer/cases.csv | tee /dev/stderr | grep -q '8 個のうち 8 個を見つけた'
