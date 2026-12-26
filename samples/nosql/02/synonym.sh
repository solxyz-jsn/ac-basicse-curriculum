. ../lib.sh
up_search
# 登録するときに、同じ意味の言葉をそろえる
api PUT items '{"settings":{"number_of_replicas":0,"analysis":{
  "char_filter":{"same":{"type":"mapping","mappings":["ノートPC => ノートパソコン","Laptop => ノートパソコン"]}},
  "analyzer":{"ja":{"type":"custom","tokenizer":"standard","char_filter":["same"],"filter":["cjk_width","lowercase","cjk_bigram"]}}}},
  "mappings":{"properties":{"name":{"type":"text","analyzer":"ja"},"text":{"type":"text","analyzer":"ja"}}}}' > /dev/null
curl -s -X POST 'http://127.0.0.1:19200/items/_bulk?refresh=true' -H 'Content-Type: application/x-ndjson' --data-binary @items.ndjson > /dev/null
search "ノートPC" '{"query":{"multi_match":{"query":"ノートPC","fields":["name^3","text"],"operator":"and"}}}'
note "登録した直後は、まだ検索に出ない"
api PUT items/_settings '{"index":{"refresh_interval":"30s"}}' > /dev/null
api PUT items/_doc/7 '{"name":"ノートパソコン 16 型","text":"大きい画面"}' > /dev/null
search "16" '{"query":{"match":{"name":"16"}}}'
echo "> 番号で直接読むと、ある"
api GET items/_doc/7 | node -pe 'JSON.parse(require("fs").readFileSync(0))._source.name'
api POST items/_refresh > /dev/null
note "索引に反映した後"
search "16" '{"query":{"match":{"name":"16"}}}'
