. ../lib.sh
up_redis
note "ログインしたとき、AP サーバー 1 が書く。30 分さわらなければ消える"
r HSET session:9f3a user sato cart 2
r EXPIRE session:9f3a 1800
note "次の要求は、AP サーバー 2 に届いた。同じ中身が読める"
r HGETALL session:9f3a
note "さわるたびに、残り時間を 30 分に戻す"
r EXPIRE session:9f3a 1800
r TTL session:9f3a
note "ログアウト"
r DEL session:9f3a
r EXISTS session:9f3a
