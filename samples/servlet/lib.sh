# 各レッスンの .sh が読み込む。アプリを起動し、コマンドを動かして、結果を出す
# レッスンの手順では、アプリを自分で起動し、別のターミナルで curl を打つ。ここは、それを自動にしたもの
export PORT=${PORT:-18080}
. "$(dirname "${BASH_SOURCE[0]}")/../utf8.sh"
URL=http://localhost:$PORT
TMP=$(mktemp -d)
APP=
SEP=:
case $(uname) in MINGW*|MSYS*) SEP=';' ;; esac
trap 'stop_app; rm -rf "$TMP"' EXIT

# 応答の番号と、移動先だけを出す / 番号とヘッダーを出す(日時は毎回変わるので除く)
STATUS='curl -s -o /dev/null -w "%{http_code} %{redirect_url}\n"'
HEAD='curl -s -D - -o /dev/null'

note() { echo "# $*"; }

start_app() {
  : > "$TMP/app.log"
  SEEN=0
  java -Dstdout.encoding=UTF-8 -cp "${CP:-../target/lib/*}" App.java > "$TMP/app.log" 2>&1 &
  APP=$!
  for _ in $(seq 1 150); do
    grep -q 起動しました "$TMP/app.log" && return
    sleep 0.2
  done
  cat "$TMP/app.log"
  echo "起動できません"
  exit 1
}

stop_app() {
  [ -n "$APP" ] && kill "$APP" 2>/dev/null && wait "$APP" 2>/dev/null
  APP=
}

# 起動できずに終わるはずのアプリを動かす
run_app() { java -Dstdout.encoding=UTF-8 -cp "$1" App.java; }

# コマンドを表示して動かす。Cookie のファイルは一時フォルダーに置く
run() {
  local shown=$1 cmd=$1 a
  shift
  for a in "$@"; do
    case $a in *[\&?\ ]*) shown="$shown '$a'" ;; *=|*) shown="$shown $a" ;; esac
    case $a in *.txt) a="$TMP/$a" ;; esac
    cmd="$cmd '$a'"
  done
  echo "\$ $shown"
  eval "$cmd" | tr -d '\r' | grep -v '^Date: ' | sed '/^$/d'
}

# HTTP のやり取りを、そのまま出す
wire() {
  echo "\$ curl -v $*"
  curl -sv "$@" 2>&1 | tr -d '\r' | grep '^[<>]' | grep -v '^< Date: \|^> User-Agent: '
}

# アプリのターミナルに、新しく出た行
log() {
  sleep 0.3
  # スタックトレースは、自分のコードの行だけを残す
  tail -n +$((SEEN + 1)) "$TMP/app.log" | grep -v '	at [a-z]\|StandardWrapperValve\|Servlet.service()\|^$' | sed 's/^/    [アプリ] /'
  SEEN=$(wc -l < "$TMP/app.log")
}
