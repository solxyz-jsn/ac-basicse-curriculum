# プロキシ役。許可した宛先だけを中継する
export LC_ALL=C
. /lab/http.sh
read_request
case "$URL" in
  http://web/*)
    if body=$(wget -q -T 2 -O- "$URL" 2>/dev/null); then
      respond '200 OK' "$body" 'Via: 1.1 proxy'
    else
      respond '502 Bad Gateway' 'プロキシから宛先に接続できません' 'Via: 1.1 proxy'
    fi ;;
  *) respond '403 Forbidden' 'この宛先への接続は許可されていません' 'Via: 1.1 proxy' ;;
esac
