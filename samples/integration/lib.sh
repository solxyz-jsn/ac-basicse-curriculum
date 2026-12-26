# レッスン 2 の .sh が読み込む。samples/linux の練習用サーバーを、受け取る側として使う
LINUX=$(cd "$(dirname "${BASH_SOURCE[0]}")/../linux" && pwd)
SSH_OPT=(-q -F "$LINUX/work/ssh_config" -i "$LINUX/work/id_ed25519" -o UserKnownHostsFile="$LINUX/work/known_hosts")
note() { echo "# $*"; }
ap() {
  echo "[受け取る側]\$ $1"
  ssh "${SSH_OPT[@]}" ap01 "{ $1
} 2>&1" < /dev/null
  echo
}
# 前の練習の残りを消し、受け取る側の道具を置く
ssh "${SSH_OPT[@]}" ap01 'rm -rf ~/in ~/done; mkdir -p ~/in; cat > ~/receive.sh' < "$(dirname "${BASH_SOURCE[0]}")/02/receive.sh"
trap 'ssh "${SSH_OPT[@]}" ap01 "rm -rf ~/in ~/done ~/receive.sh" < /dev/null' EXIT
