# AP サーバー役
export LC_ALL=C
. /lab/http.sh
read_request
case "$URL" in
  /orders) respond '200 OK' '受注一覧: 3 件' ;;
  *) respond '404 Not Found' 'ページがありません' ;;
esac
