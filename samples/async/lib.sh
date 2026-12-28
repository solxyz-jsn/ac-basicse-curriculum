# Kafka と RabbitMQ の練習環境。01 の <名前>.sh が読み込む。片付けは、bash lib.sh stop
KAFKA=async-kafka; RABBIT=async-rabbit
if [ "$1" = stop ]; then docker rm -f $KAFKA $RABBIT > /dev/null 2>&1; echo "片付けました"; exit; fi

# はじめての取得の経過が、結果に混ざらないように、先に取得する
fetch() { docker image inspect "$1" > /dev/null 2>&1 || docker pull -q "$1" > /dev/null || exit 1; }

k() { docker exec -i $KAFKA "/opt/kafka/bin/kafka-$1.sh" --bootstrap-server localhost:9092 "${@:2}" 2> /dev/null; }

up_kafka() {
  if [ -z "$(docker ps -q -f "name=^$KAFKA\$")" ]; then
    docker rm -f $KAFKA > /dev/null 2>&1
    fetch apache/kafka:4.1.0
    docker run -d --name $KAFKA apache/kafka:4.1.0 > /dev/null || exit 1
    until k topics --list > /dev/null; do sleep 1; done
  fi
  for t in $(k topics --list | grep -v '^__'); do k topics --delete --topic "$t" > /dev/null; done
  for g in $(k consumer-groups --list); do k consumer-groups --delete --group "$g" > /dev/null; done
}

# 読み終わるまで待って、区画ごとに並べて見せる
read_all() {
  k console-consumer --topic orders --group "$1" --from-beginning --timeout-ms "${2:-6000}" \
    --property print.partition=true --property print.key=true --property key.separator=' ' | sort -s -k1,1 | tr '\t' ' '
}

api() { curl -s -u guest:guest -X "$1" "http://127.0.0.1:15673/api/$2" -H 'Content-Type: application/json' ${3:+-d "$3"}; }

up_rabbit() {
  if [ -z "$(docker ps -q -f "name=^$RABBIT\$")" ]; then
    docker rm -f $RABBIT > /dev/null 2>&1
    fetch rabbitmq:4-management-alpine
    docker run -d --name $RABBIT -p 127.0.0.1:15673:15672 rabbitmq:4-management-alpine > /dev/null || exit 1
    until api GET overview | grep -q rabbitmq_version; do sleep 1; done
  fi
  for q in stock mail; do api DELETE "queues/%2F/$q" > /dev/null; done
  api DELETE exchanges/%2F/orders > /dev/null
}

note() { echo "# $*"; }
