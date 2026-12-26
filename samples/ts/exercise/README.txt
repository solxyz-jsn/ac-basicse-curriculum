総合演習  動いている JavaScript に、型を付ける

stock.js は、在庫の画面の計算の部分(架空)。動いているが、月に 1 回くらい、
「在庫の合計がおかしい」「画面が真っ白になる」と連絡が来る。

作るもの
  1. stock.ts   stock.js に型を付けたもの。any と as を使わない
                在庫の型は、samples/openapi/exercise/answer/stock.yaml から作る
                  node ../03/types.mjs ../../openapi/exercise/answer/stock.yaml > stock-types.ts
  2. memo.txt   型を付けて見つかった誤り 4 つと、それぞれ、画面で何が起きていたか

確かめ方
  bash check.sh            stock.ts を調べる
  bash check.sh answer     答えの例を調べる
