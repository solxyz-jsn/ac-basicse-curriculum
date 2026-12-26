# Redis と OpenSearch の練習環境。各レッスンの <名前>.sh が読み込む
# 毎回まっさらにしてから動かす。片付けは、bash lib.sh stop
REDIS=nosql-redis; SEARCH=nosql-search
if [ "$1" = stop ]; then docker rm -f $REDIS $SEARCH > /dev/null 2>&1; echo "片付けました"; exit; fi

up_redis() {
  if [ -z "$(docker ps -q -f "name=^$REDIS\$")" ]; then
    docker rm -f $REDIS > /dev/null 2>&1
    docker run -d --name $REDIS -p 127.0.0.1:16379:6379 redis:8-alpine > /dev/null || exit 1
    until docker exec $REDIS redis-cli ping > /dev/null 2>&1; do sleep 0.2; done
  fi
  docker exec $REDIS redis-cli flushall > /dev/null
}

up_search() {
  if [ -z "$(docker ps -q -f "name=^$SEARCH\$")" ]; then
    docker rm -f $SEARCH > /dev/null 2>&1
    # 練習用に、認証を切っている。手元の PC の中だけで使う
    docker run -d --name $SEARCH -p 127.0.0.1:19200:9200 -e discovery.type=single-node -e DISABLE_SECURITY_PLUGIN=true \
      -e DISABLE_INSTALL_DEMO_CONFIG=true -e OPENSEARCH_JAVA_OPTS="-Xms512m -Xmx512m" opensearchproject/opensearch:3.10.1 > /dev/null || exit 1
  fi
  for _ in $(seq 120); do curl -s -f -o /dev/null 'http://127.0.0.1:19200/_cluster/health?wait_for_status=yellow&timeout=1s' && break; sleep 1; done
  curl -s -X DELETE 'http://127.0.0.1:19200/items*' > /dev/null
}

note() { echo "# $*"; }

# redis-cli を打って、打った内容と結果を見せる
r() { echo "> $*"; docker exec $REDIS redis-cli "$@"; }

# OpenSearch に送る
api() { curl -s -X "$1" "http://127.0.0.1:19200/$2" -H 'Content-Type: application/json' ${3:+--data-binary "$3"}; }
# 検索して、見つかった商品の名前を、点数の高い順に見せる
search() {
  echo "> $1"
  api GET items/_search "$2" | node -e '
    let s = ""; process.stdin.on("data", (d) => (s += d)).on("end", () => {
      const { hits } = JSON.parse(s)
      console.log(hits.total.value + " 件")
      for (const h of hits.hits) console.log("  " + h._source.name)
    })'
}
