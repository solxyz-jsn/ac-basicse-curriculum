# ap 'コマンド' : 練習用サーバーに sato で入ってコマンドを動かし、「[sato@ap01 ~]$ コマンド」と出力を表示する
# dir=フォルダ と書くと、そのフォルダで動かす
# 出力に PID や使用量など毎回変わる値が入るスクリプトには「# 毎回変わる」と書く。test.sh は動くことだけを確かめる
cd "$(dirname "$0")/.." || exit 1
dir="~"
quiet() { ssh -F work/ssh_config ap01 "$1" > /dev/null 2>&1 < /dev/null; }
ap() {
  echo "[sato@ap01 $([ "$dir" = "~" ] && echo "~" || basename "$dir")]\$ $1"
  ssh -F work/ssh_config ap01 "cd $dir; { $1
} 2>&1" < /dev/null
  echo
}
break_lab() { bash break.sh "$1" > /dev/null; trap 'bash start.sh > /dev/null' EXIT; }
