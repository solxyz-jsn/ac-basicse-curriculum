総合演習  在庫の画面を、SPA で作る

在庫の一覧、検索、登録の画面を作る。画面の部品やファイルの分け方は、自分で決める。

渡すもの
  start/index.html、start/main.ts   画面の入口。ここから始める
  server.mjs                        在庫の API。node server.mjs で起動すると、18100 番で動く

API
  GET  /api/stocks?name=ねじ   → 200 [{ "code": "P00001", "name": "六角ねじ", "quantity": 120 }]
  POST /api/stocks             { "code", "name", "quantity" }
                               → 201 登録したもの
                               → 400 { "title", "errors": [{ "field", "message" }] }
                               → 409 { "title" }  同じ商品コードがある

決めごと(採点が、この印を使う)
  /stocks        一覧。名前の入力欄は id="name"。Enter で検索できる
                 条件は、アドレスの ?name= に入る
                 0 件なら「該当する商品はありません」。失敗は role="alert" の所に出す
  /stocks/new    登録。入力欄は id="code"、id="name"、id="quantity"。ボタンは id="save"
                 成功したら一覧へ移る。400 の誤りは、項目の近くに出す
                 409 と、そのほかの失敗は role="alert" の所に出し、入力を消さない

確かめ方
  bash check.sh            start/ の画面を採点する
  bash check.sh answer     答えの例を採点する
自分で開くとき
  node server.mjs と、別の画面で npx vite start(このフォルダで動かす)
