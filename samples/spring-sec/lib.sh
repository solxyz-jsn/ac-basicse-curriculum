# 各レッスンの .sh が読み込む。クッキーを覚えておき、ブラウザーの代わりに動く
. ../../spring-core/lib.sh
JAR=$TMP/cookies

# curl を打ち、番号、行き先、クッキー、本文だけを出す。本文が HTML のときは、そう書くだけにする
web() {
  local shown= a
  for a in "$@"; do
    case $a in *[\&?\ {\<]*) shown="$shown '$a'" ;; *) shown="$shown $a" ;; esac
  done
  echo "\$ curl -i -b cookies -c cookies$shown"
  curl -s -i -b "$JAR" -c "$JAR" "$@" | tr -d '\r' > "$TMP/res"
  sed '/^$/q' "$TMP/res" | grep '^HTTP\|^Location\|^Set-Cookie\|^WWW-Authenticate'
  if grep -q '^Content-Type: text/html' "$TMP/res"; then echo "(HTML の画面)"
  else sed '1,/^$/d' "$TMP/res"; echo; fi
  echo
}

# 画面の HTML に入っている CSRF トークン
token() {
  curl -s -b "$JAR" -c "$JAR" "$URL$1" | sed -n 's/.*name="_csrf"[^>]*value="\([^"]*\)".*/\1/p' | head -1
}
