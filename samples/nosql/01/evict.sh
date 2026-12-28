. ../lib.sh
up_redis
try() {
  docker exec $REDIS redis-cli flushall > /dev/null
  docker exec $REDIS redis-cli config set maxmemory 5mb > /dev/null
  docker exec $REDIS redis-cli config set maxmemory-policy "$1" > /dev/null
  # ログイン中の 100 人。その後で、1 件 10 KB の商品のキャッシュを 1,000 件(上限の約 2 倍)入れる
  docker exec $REDIS sh -c 'for i in $(seq 100); do echo "SET session:$i user EX 1800"; done | redis-cli > /dev/null
    v=$(head -c 10000 /dev/zero | tr "\0" x); for i in $(seq 1000); do echo "SET item:$i $v EX 3600"; done | redis-cli > /dev/null 2>&1'
  left=$(docker exec $REDIS redis-cli --scan --pattern 'session:*' | wc -l)
  if [ "$left" -eq 100 ]; then echo "ログイン中の 100 人: 全員残っている"; else echo "ログイン中の 100 人: 何人か消えた"; echo "残り $left 人" >&2; fi
  r SET order:1 new | sed '/^$/d'
}
note "noeviction(初期の設定): いっぱいになったら、書き込みを断る"
try noeviction
note "allkeys-lru: いっぱいになったら、しばらく使っていないものから消す"
try allkeys-lru
docker exec $REDIS redis-cli config set maxmemory 0 > /dev/null
docker exec $REDIS redis-cli config set maxmemory-policy noeviction > /dev/null
