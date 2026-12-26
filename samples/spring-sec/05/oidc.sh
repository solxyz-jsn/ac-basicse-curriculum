. ../lib.sh
# 認証サーバー(localhost:9000)と、アプリ(127.0.0.1)の 2 つを起動する
# 名前を変えているのは、同じ名前だとポートが違ってもクッキーが混ざるため
AUTH_URL=http://localhost:19000
APP_PORT=$PORT java -jar auth/target/app.jar --server.port=19000 > "$TMP/auth.log" 2>&1 &
AUTH=$!
trap 'kill $AUTH 2> /dev/null; stop_app; rm -rf "$TMP"' EXIT
for _ in $(seq 100); do curl -s -o /dev/null "$AUTH_URL/login" && break; sleep 0.2; done
export ISSUER=$AUTH_URL ARCHIVE=app/target/app.jar
start_app
URL=http://127.0.0.1:$PORT

step() { # 見出し、curl の引数。Location を NEXT に入れる
  echo "# $1"; shift
  local last=${!#}
  curl -s -i -b "$JAR" -c "$JAR" "$@" | tr -d '\r' > "$TMP/res"
  head -1 "$TMP/res"
  NEXT=$(sed -n 's/^Location: //p' "$TMP/res")
  if [ -n "$NEXT" ]; then
    case $NEXT in /*) NEXT=$(echo "$last" | cut -d/ -f1-3)$NEXT ;; esac
    echo "→ $NEXT" | sed 's/?/\n    ?/; s/&/\n    \&/g' | sed "s/:19000/:9000/g; s/:$PORT/:8080/g; s/%3A19000/:9000/g; s/%3A$PORT/:8080/g"
  fi
  echo
}
step "1. アプリの画面を開く。ログインしていない" "$URL/me"
step "2. アプリが、認証サーバーへ送り出す" "$NEXT"
AUTHORIZE=$NEXT
step "3. 認証サーバーも、だれか知らない。ログインの画面へ" -H 'Accept: text/html' "$NEXT"
t=$(curl -s -b "$JAR" -c "$JAR" "$AUTH_URL/login" | sed -n 's/.*name="_csrf"[^>]*value="\([^"]*\)".*/\1/p' | head -1)
step "4. 認証サーバーの画面で、ログインする" -d username=sato -d password=sato-pass -d "_csrf=$t" "$AUTH_URL/login"
step "5. 認証サーバーが、引換券(code)を持たせて、アプリへ戻す" "$NEXT"
CALLBACK=$NEXT
step "6. アプリが、引換券をトークンに換え、ログインが終わる" "$NEXT"
echo "# 7. アプリの画面が見られる"
curl -s -b "$JAR" "$URL/me" | sed "s/:19000/:9000/"; echo
echo
step "5 の URL を、別の人のブラウザーで開く" -b /dev/null -c /dev/null "$CALLBACK"
