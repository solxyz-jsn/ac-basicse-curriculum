. ../lib.sh
start_app
t=$(token /login)
curl -s -o /dev/null -b "$JAR" -c "$JAR" -d username=sato -d password=sato-pass -d "_csrf=$t" "$URL/login"
cp "$JAR" "$TMP/stolen"
t=$(token /logout)
note "ログアウトする"
web -d "_csrf=$t" "$URL/logout"
note "ログアウトの前のクッキーを、取っておいた人が使う"
cp "$TMP/stolen" "$JAR"
web "$URL/orders"
