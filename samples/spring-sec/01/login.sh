. ../lib.sh
start_app
note "だれでも見られる"
web "$URL/"
note "ログインしていない。ログインの画面へ送られる"
web "$URL/orders"
t=$(token /login)
note "パスワードが違う"
web -d username=sato -d password=wrong -d "_csrf=$t" "$URL/login"
t=$(token /login)
note "ログインする。クッキーの番号が変わる"
web -d username=sato -d password=sato-pass -d "_csrf=$t" "$URL/login"
note "もう一度。今度は見られる"
web "$URL/orders"
