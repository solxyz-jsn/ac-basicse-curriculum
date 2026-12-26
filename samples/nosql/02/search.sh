. ../lib.sh
up_search
note "はじめの設定では、日本語が 1 文字ずつに分かれる"
api GET _analyze '{"analyzer":"standard","text":"東京都"}' | node -pe 'JSON.parse(require("fs").readFileSync(0)).tokens.map((t) => t.token).join(" / ")'
note "cjk は、2 文字ずつ重ねて分ける"
api GET _analyze '{"analyzer":"cjk","text":"東京都"}' | node -pe 'JSON.parse(require("fs").readFileSync(0)).tokens.map((t) => t.token).join(" / ")'

fill() {
  curl -s -X DELETE http://127.0.0.1:19200/items > /dev/null
  api PUT items "$1" > /dev/null
  curl -s -X POST 'http://127.0.0.1:19200/items/_bulk?refresh=true' -H 'Content-Type: application/x-ndjson' --data-binary @items.ndjson > /dev/null
}
note "standard で作った索引。「京」か「都」のどちらかがあれば、見つかってしまう"
fill '{"settings":{"number_of_replicas":0}}'
search "京都" '{"query":{"match":{"name":"京都"}}}'
note "cjk で作り直した索引。東京タワーは消えた。「東京都」にも「京都」の 2 文字があるので、まだ残る"
fill '{"settings":{"number_of_replicas":0},"mappings":{"properties":{"name":{"type":"text","analyzer":"cjk"},"text":{"type":"text","analyzer":"cjk"}}}}'
search "京都" '{"query":{"match":{"name":"京都"}}}'
note "名前に出てくるものを、説明に出てくるものより上にする"
search "ノートパソコン(名前を 3 倍)" '{"query":{"multi_match":{"query":"ノートパソコン","fields":["name^3","text"]}}}'
