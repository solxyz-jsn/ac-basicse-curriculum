#!/usr/bin/env bash
# main.tf が、4 つの条件を満たすかを調べる。使い方: bash check.sh [answer]
cd "$(dirname "$0")/$1" || exit 1
. "$(git rev-parse --show-toplevel)/samples/iac/lib.sh"
fail=0
judge() { if [ "$1" = 0 ]; then echo "○ $2"; else echo "× $2"; fail=1; fi; }
# 値は環境変数で渡す(宣言していない変数は、無視される)
box() { in_box sh -c "TF_VAR_env=${ENV_NAME:-prod} TF_VAR_db_password=Kakunin-1 $*" 2>&1; }

box "terraform apply -no-color -auto-approve" > apply.log || { cat apply.log; exit 1; }
plan=$(box "TF_VAR_ap_servers='[\"ap2\",\"ap3\"]' terraform plan -no-color")
echo "ap1 を外したときの計画: $(grep '^Plan:' <<< "$plan")"
grep -q '^Plan: 0 to add, 0 to change, 1 to destroy' <<< "$plan"; judge $? "1. ap1 を外しても、ほかのサーバーは変わらない"
! grep -qE 'password *= *"' main.tf && ! grep -qE 'Orders#2024|Kakunin-1' apply.log; judge $? "2. パスワードが、コードと plan に出ない"
! ENV_NAME=dev box "terraform plan -no-color" > /dev/null; judge $? "3. 知らない環境の名前は、エラーになる"
grep -qE '^ *version *= *"(= *)?[0-9]+\.[0-9]+\.[0-9]+"' main.tf; judge $? "4. プロバイダーの版を固定している"
exit $fail
