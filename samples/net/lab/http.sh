# HTTP の 1 回分のやりとりを、シェルで読み書きする部品(練習用)
CR=$(printf '\r')
read_request() {
  read -r METHOD URL _ || exit 0
  COOKIE= LENGTH=0 BODY=
  while read -r line; do
    line=${line%$CR}
    [ -z "$line" ] && break
    case "$line" in
      [Cc]ookie:*) COOKIE=${line#*: } ;;
      [Cc]ontent-[Ll]ength:*) LENGTH=${line#*: } ;;
    esac
  done
  [ "$LENGTH" -gt 0 ] && BODY=$(head -c "$LENGTH")
}
# respond 状態 本文 [追加のヘッダ]
respond() {
  printf 'HTTP/1.1 %s\r\n' "$1"
  printf 'Content-Type: text/plain; charset=UTF-8\r\n'
  [ -n "$3" ] && printf '%s\r\n' "$3"
  printf 'Content-Length: %s\r\nConnection: close\r\n\r\n%s\n' $((${#2} + 1)) "$2"
}
