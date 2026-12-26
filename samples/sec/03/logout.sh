#!/usr/bin/env bash
# ログアウトした後、写しておいた番号で開く
. ../lib.sh
for kind in bad good; do
  jar=$TMP/$kind
  curl -s -o /dev/null -c $jar $URL/login
  curl -s -o /dev/null -b $jar -c $jar -d id=sato $URL/good/login
  id=$(awk '/JSESSIONID/ {print $7}' $jar)
  note "$kind"
  echo "佐藤さん  POST /$kind/logout → $(curl -s -b JSESSIONID=$id -X POST $URL/$kind/logout)"
  echo "写した番号で GET /me       → $(curl -s -b JSESSIONID=$id $URL/me)"
  echo
done
