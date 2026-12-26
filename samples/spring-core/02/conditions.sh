. ../lib.sh
show() { start_app "$@"; cat "$TMP/app.log"; stop_app; }
note "そのまま起動する"
show
note "自分で NoticeSender の Bean を作る"
show --spring.profiles.active=mail
note "設定で止める"
show --notice.enabled=false
