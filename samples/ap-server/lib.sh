# 各レッスンの .sh が読み込む
#   利用者 → web(nginx か Apache のコンテナ、18088 番) → ap1(18091 番)、ap2(18092 番)
ROOT=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
. "$(dirname "${BASH_SOURCE[0]}")/../utf8.sh"
URL=http://localhost:18088
TMP=$(mktemp -d)
AP1=; AP2=
trap 'stop_web; stop_ap 1; stop_ap 2; rm -rf "$TMP"' EXIT

note() { echo "# $*"; }

# start_ap 番号 [ログインを置くフォルダ]
start_ap() {
  local n=$1; shift
  : > "$TMP/ap$n.log"
  java -Dstdout.encoding=UTF-8 "$ROOT/App.java" "ap$n" "1809$n" "$@" > "$TMP/ap$n.log" 2>&1 &
  eval "AP$n=$!"
  for _ in $(seq 100); do grep -q 起動しました "$TMP/ap$n.log" && return; sleep 0.2; done
  cat "$TMP/ap$n.log"; echo "起動できません"; exit 1
}
stop_ap() {
  local p; eval "p=\$AP$1"
  [ -n "$p" ] && kill "$p" 2> /dev/null && wait "$p" 2> /dev/null
  eval "AP$1="
}

# start_web nginx 設定ファイル / start_web apache 設定ファイル
start_web() {
  local image=nginx:1.30-alpine-slim conf=/etc/nginx/conf.d/default.conf html=/usr/share/nginx/html
  [ "$1" = apache ] && image=httpd:2.4-alpine conf=/usr/local/apache2/conf/httpd.conf html=/usr/local/apache2/htdocs
  docker rm -f ap-lab-web > /dev/null 2>&1
  # はじめての取得の経過が、結果に混ざらないようにする
  docker image inspect "$image" > /dev/null 2>&1 || docker pull -q "$image" > /dev/null || exit 1
  docker run -d --name ap-lab-web --add-host host.docker.internal:host-gateway -p 127.0.0.1:18088:80 \
    -v "$(cd "$(dirname "$2")" && pwd)/$(basename "$2"):$conf:ro" -v "$ROOT/html:$html:ro" "$image" > /dev/null || exit 1
  for _ in $(seq 50); do curl -s -o /dev/null "$URL/" && return; sleep 0.2; done
  docker logs ap-lab-web; exit 1
}
stop_web() { docker rm -f ap-lab-web > /dev/null 2>&1; }

# 番号と本文を出す。応答がエラーのページなら、題だけを出す
get() {
  echo "\$ curl -i $*"
  curl -s -o "$TMP/body" -D "$TMP/head" -b "$TMP/cookie" -c "$TMP/cookie" "$@"
  echo "$(head -1 "$TMP/head" | cut -d' ' -f2)$(tr -d '\r' < "$TMP/head" | sed -n 's/^[Ll]ocation: / → /p')"
  if grep -qi '<title>.*[0-9]' "$TMP/body"; then sed -n 's/.*<title>\(.*\)<\/title>.*/\1/p' "$TMP/body"; else cat "$TMP/body"; fi
}
# Web サーバーの、失敗の記録
weblog() {
  sleep 0.3
  docker logs ap-lab-web 2>&1 | grep '\[error\]\|:error\]' | tail -1 \
    | sed -E 's/^[0-9/: ]+//; s/^\[[^]]*\] //; s/\[pid[^]]*\] //; s/[0-9]+#[0-9]+: \*[0-9]+ //; s/, client: [^,]*//; s/\[client [^]]*\] //; s#(http://|HTTP: )[0-9.]+#\1(ap1 の IP)#; s/[0-9.]+:1809/(ap1 の IP):1809/' | sed 's/^/    [web の error_log] /'
}
