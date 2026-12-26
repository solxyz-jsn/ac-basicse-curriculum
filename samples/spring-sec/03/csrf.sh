. ../lib.sh
start_app
t=$(token /login)
curl -s -o /dev/null -b "$JAR" -c "$JAR" -d username=sato -d password=sato-pass -d "_csrf=$t" "$URL/login"
note "罠のページから送られた形。クッキーは付いているが、トークンがない"
web -d mail=evil@example.com "$URL/mail"
t=$(token /mail)
note "自分のサイトの画面から送る。トークンがある"
web -d mail=sato2@example.com -d "_csrf=$t" "$URL/mail"
note "GET で変える作りだと、トークンを確かめられない"
web "$URL/mail/change?mail=evil@example.com"
