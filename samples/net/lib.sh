# pc コマンド / web コマンド : 練習環境の中でコマンドを動かし、「$ コマンド」と出力を表示する
cd "$(dirname "$0")/.." || exit 1
in_host() {
  echo "$1\$ $2"
  docker compose exec -T "$1" sh -c "{ $2
} 2>&1" < /dev/null
  echo
}
pc() { in_host pc "$1"; }
web() { in_host web "$1"; }
break_lab() { bash break.sh "$1" > /dev/null; trap 'bash fix.sh > /dev/null' EXIT; }
