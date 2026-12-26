. ../lib.sh
start_app
log
note "chain.doFilter を呼び忘れたフィルタがあると"
run "$STATUS" "$URL/forgot"
log
note "Servlet が例外を投げたとき、記録のフィルタから見える番号"
run "$STATUS" "$URL/broken"
log
