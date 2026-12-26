. ../lib.sh
up_rabbit
get() {
  api POST "queues/%2F/$1/get" "{\"count\":$2,\"ackmode\":\"$3\",\"encoding\":\"auto\"}" \
    | node -pe 'JSON.parse(require("fs").readFileSync(0)).map((m) => m.payload + (m.redelivered ? "(2 回目)" : "")).join("、") || "なし"'
}
note "受け口(orders)に、在庫とメールの 2 つの箱をつなぐ"
api PUT exchanges/%2F/orders '{"type":"fanout","durable":true}'
for q in stock mail; do
  api PUT "queues/%2F/$q" '{"durable":true}'
  api POST "bindings/%2F/e/orders/q/$q" '{}' > /dev/null
done
for m in m1 m2 m3; do
  api POST exchanges/%2F/orders/publish "{\"properties\":{\"delivery_mode\":2},\"routing_key\":\"\",\"payload\":\"$m\",\"payload_encoding\":\"string\"}" > /dev/null
done
note "在庫の係 1 が m1 を受け取ったが、「済んだ」と言わずに落ちた"
get stock 1 reject_requeue_true
note "箱に戻り、係 2 が受け取る。今度は「済んだ」と言う"
get stock 1 ack_requeue_false
note "残りを受け取る"
get stock 10 ack_requeue_false
note "済んだものは、箱から消えている"
get stock 10 ack_requeue_false
note "メールの箱には、別の写しが残っている"
get mail 10 ack_requeue_false
