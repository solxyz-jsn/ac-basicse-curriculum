. ../lib.sh
note "本番で、環境変数を渡し忘れた"
run_app --spring.profiles.active=prod | sed -n '1p; /^Description/,$p'
note "ありえない値"
run_app --orders.free-from=0 | sed -n '1p; /^Description/,$p'
