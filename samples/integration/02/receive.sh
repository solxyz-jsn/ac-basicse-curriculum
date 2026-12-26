# 受け取る側。ファイルがあれば取り込み、終わったら done へ移す(練習用サーバーに置く)
f=~/in/$1
[ -f "$f" ] || { echo "まだ届いていない"; exit; }
echo "$(wc -l < "$f") 件を取り込んだ"
mkdir -p ~/done && cp "$f" ~/done/
