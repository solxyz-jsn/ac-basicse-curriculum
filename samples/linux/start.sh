#!/usr/bin/env bash
# 練習用サーバーを新しく作り直して起動し、SSH で入れるようにする(壊した環境を戻すときも使う)
cd "$(dirname "$0")" || exit 1
if [ -f .quiz ]; then
  case "$(cat .quiz)" in
    1) echo "答え: ログを置くディスクがいっぱいだった" ;;
    2) echo "答え: 設定ファイルを、app が読めない権限に変えてしまっていた" ;;
    3) echo "答え: 終わらない集計処理が CPU を使い続けていた" ;;
    4) echo "答え: 設定ファイルの値が書き間違っていた" ;;
  esac
  rm .quiz
fi
mkdir -p work
[ -f work/id_ed25519 ] || ssh-keygen -q -t ed25519 -N '' -C practice -f work/id_ed25519 || exit 1
cat > work/ssh_config <<CONF
Host ap01
  HostName 127.0.0.1
  Port 2222
  User sato
  IdentityFile work/id_ed25519
  IdentitiesOnly yes
  UserKnownHostsFile work/known_hosts
  StrictHostKeyChecking accept-new
CONF
rm -f work/known_hosts
docker compose up -d --build --force-recreate -t 1 > work/start.log 2>&1 \
  || { echo "起動できませんでした。work/start.log を見てください" >&2; exit 1; }
docker compose exec -T ap01 bash -c '
  install -d -o sato -g sato -m 700 /home/sato/.ssh
  cat > /home/sato/.ssh/authorized_keys
  chown sato:sato /home/sato/.ssh/authorized_keys; chmod 600 /home/sato/.ssh/authorized_keys' < work/id_ed25519.pub
for _ in $(seq 40); do
  ssh -F work/ssh_config -o ConnectTimeout=2 ap01 systemctl is-active --quiet order crond 2> /dev/null \
    && { echo "練習用サーバーの準備ができました"; exit 0; }
  sleep 0.5
done
echo "サーバーに入れません。docker compose logs を見てください" >&2
exit 1
