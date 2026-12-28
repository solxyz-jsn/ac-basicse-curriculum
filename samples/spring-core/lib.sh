# spring-core と thymeleaf の各レッスンの .sh が読み込む。target/app.jar を起動し、コマンドを動かして、結果を出す
# レッスンの手順では、アプリを自分で起動し、別のターミナルで curl を打つ。ここは、それを自動にしたもの
export PORT=${PORT:-18081}
. "$(dirname "${BASH_SOURCE[0]}")/../utf8.sh"
URL=http://localhost:$PORT
TMP=$(mktemp -d)
APP=
trap 'stop_app; rm -rf "$TMP"' EXIT

JSON='Content-Type: application/json'
# ログを、種類とメッセージだけにする(日時やプロセス番号は毎回変わる)
PATTERN='--logging.pattern.console=%p %m%n%ex{1}'

note() { echo "# $*"; }

# 起動して、最後まで待つ。引数はアプリに渡す
start_app() {
  : > "$TMP/app.log"
  java -Duser.language=ja -Dstdout.encoding=UTF-8 -jar "${ARCHIVE:-target/app.jar}" --server.port="$PORT" "$PATTERN" "$@" > "$TMP/app.log" 2>&1 &
  APP=$!
  for _ in $(seq 1 200); do
    curl -s -o /dev/null "$URL/" && { SEEN=$(wc -l < "$TMP/app.log"); return; }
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

# サーバーではないアプリを、終わるまで動かす
run_app() {
  echo "\$ ${SHOW:+$SHOW }java -jar target/app.jar$(printf ' %s' "$@" | sed 's/ $//')"
  env $SHOW java -Duser.language=ja -Dstdout.encoding=UTF-8 -jar target/app.jar "$PATTERN" "$@" 2>&1 | sed '/^$/d'
}

# curl のコマンドを表示して動かす。番号と、本文を出す
call() {
  local shown= a
  for a in "$@"; do
    case $a in *[\&?\ {\<]*) shown="$shown '$a'" ;; *) shown="$shown $a" ;; esac
  done
  echo "\$ curl -i$shown"
  curl -s -i "$@" | tr -d '\r' | grep -v '^Date: \|^Transfer-Encoding\|^Connection\|^Keep-Alive\|^Content-Length\|^Vary\|^Content-Language\|^Set-Cookie: JSESSIONID' | sed '/^$/d'
  echo
}

# アプリのターミナルに、新しく出た行
log() {
  sleep 0.3
  tail -n +$((SEEN + 1)) "$TMP/app.log" | grep -v 'Initializing\|Completed initialization\|^$\|^	at ' | sed 's/^/    [アプリ] /'
  SEEN=$(wc -l < "$TMP/app.log")
}
