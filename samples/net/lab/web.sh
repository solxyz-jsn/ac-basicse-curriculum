# Web サーバー役。/orders だけを AP サーバーに頼み、ほかは自分で返す
export LC_ALL=C
. /lab/http.sh
read_request
case "$METHOD $URL" in
  'GET /') respond '200 OK' 'トップページ' ;;
  'GET /orders')
    if body=$(wget -q -T 2 -O- http://app:8080/orders 2>/dev/null); then
      respond '200 OK' "$body"
    else
      respond '502 Bad Gateway' 'AP サーバーから応答がありません'
    fi ;;
  'GET /old') respond '301 Moved Permanently' '引っ越しました' 'Location: http://web/' ;;
  'POST /login')
    if [ "$BODY" = 'user=sato' ]; then
      respond '200 OK' 'ログインしました' 'Set-Cookie: SESSION=abc123; HttpOnly'
    else
      respond '400 Bad Request' 'user を送ってください'
    fi ;;
  'GET /mypage')
    case "$COOKIE" in
      *SESSION=abc123*) respond '200 OK' 'sato さんのページ' ;;
      *) respond '401 Unauthorized' 'ログインしてください' ;;
    esac ;;
  *) respond '404 Not Found' 'ページがありません' ;;
esac
