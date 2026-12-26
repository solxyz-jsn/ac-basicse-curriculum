#!/usr/bin/env bash
cd "$(dirname "$0")"
export BASE=$(mktemp -d) PORT=18097 APP=$PWD/App.java LC_ALL=${LC_ALL:-en_US.UTF-8}
trap 'kill "$(cat "$BASE/pid")" 2> /dev/null; rm -rf "$BASE" "$W"' EXIT
W=$(mktemp -d)
make() { rm -rf "$W/$1"; mkdir "$W/$1"; echo "$1" > "$W/$1/VERSION"; }
deploy() { echo "\$ bash deploy.sh $1"; bash deploy.sh "$W/$1" "$1"; echo "終了コード $?"; echo "利用者に見えるもの: $(curl -s http://localhost:$PORT/)"; echo; }

make 1.0.0; deploy 1.0.0
make 1.1.0; deploy 1.1.0
make 1.2.0; touch "$W/1.2.0/BROKEN"; deploy 1.2.0
echo "\$ ls releases; readlink current"
ls "$BASE/releases"; basename "$(readlink "$BASE/current")"
