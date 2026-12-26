#!/usr/bin/env bash
# 5 つの攻撃と、ふつうの使い方を試す。全部できたら 0 で終わる。引数は App.java のあるフォルダ
cd "$(dirname "$0")/${1:-.}" || exit 1
PORT=${PORT:-18082}
URL=http://127.0.0.1:$PORT
java -Dstdout.encoding=UTF-8 App.java "$PORT" & app=$!
trap 'kill $app 2>/dev/null; wait $app 2>/dev/null' EXIT
for _ in $(seq 100); do curl -s -o /dev/null $URL/ && break; sleep 0.2; done
bad=0

# 攻撃 名前 出てはいけない文字 curl の引数
attack() {
  local name=$1 ng=$2; shift 2
  if curl -s -i "$@" | grep -q -- "$ng"; then echo "破られた  $name"; bad=1; else echo "守れた    $name"; fi
}
# ふつう 名前 出るはずの文字 curl の引数
normal() {
  local name=$1 ok=$2; shift 2
  if curl -s -i "$@" | grep -q -- "$ok"; then echo "動く      $name"; else echo "壊れた    $name"; bad=1; fi
}
attack "1 他人の申請" 休暇の申請 -H 'X-User: sato' "$URL/applications?id=2"
attack "2 script のタグ" '<script>' -G --data-urlencode 'q=<script>alert(1)</script>' $URL/search
attack "3 別のフォルダのファイル" 公開していない "$URL/files?name=../secret.txt"
attack "4 内部の情報" 'NumberFormatException\|App.java' -H 'X-User: sato' "$URL/applications?id=abc"
attack "5 外の URL" 'evil.example' "$URL/login?next=//evil.example/"
normal "自分の申請" 備品の購入 -H 'X-User: sato' "$URL/applications?id=1"
normal "ふつうの検索" 「見積」の結果 -G --data-urlencode 'q=見積' $URL/search
normal "添付ファイル" 見積書 "$URL/files?name=quote.txt"
normal "ログインの後に戻る" 'ocation: /applications?id=1' "$URL/login?next=/applications?id=1"
exit $bad
