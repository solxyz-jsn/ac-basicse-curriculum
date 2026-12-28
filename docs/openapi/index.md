---
roadmapId: openapi
title: "OpenAPI"
stage: api
kind: rec
level: 2
status: review
hours: 5
owner: "教育推進チーム"
prerequisites: [rest, js]
---

# OpenAPI

## このカリキュラムの位置づけ

Excel の API 仕様書から脱却する入口になります。

Excel の仕様書は、人が読むためのものです。書き漏れがあっても、実装とずれても、だれも教えてくれません。OpenAPI は、API の仕様を**機械が読める決まった形**で書く方法です。同じことを書くだけなのに、書き漏れを探す、にせのサーバーを動かす、コードを作る、実装とのずれを見つける、が機械にできるようになります。

## 到達目標

OpenAPI を設計書の正本にし、そこからコードと文書を生成できる。

- 使う人が聞かずに済む仕様書を、OpenAPI で書ける
- 仕様書を先に決め、画面とサーバーを同時に作り始められる
- 作られたコードと、人が書くコードを分けて置ける
- 動いている API を仕様書と比べ、ずれを自動で見つけられる

## 前提知識

- [REST API 設計](../rest/)
- [JavaScript](../js/)

サンプルは Node.js と Java 25 で動かします。サイトのリポジトリの一番上で、`npm ci` を 1 回動かしておきます(YAML を読む部品を入れるため)。

## レッスン

1. [OpenAPI の記述](./01)
2. [スキーマ駆動開発](./02)
3. [openapi-generator によるコード生成](./03)
4. [仕様と実装のずれの検出](./04)

## 総合演習

Excel で書かれた在庫 API の仕様書を、OpenAPI に置き換えます。

- **入力:** `samples/openapi/exercise`(`README.txt`、`excel.csv`、`check.sh`)
- **成果物:** `stock.yaml` と、Excel のとおりにしなかった所の理由を書いた `memo.txt`
- **採点観点:** `check.sh` が全部 ○ になったか/「同上」や「コード表参照」を、仕様書だけで分かる形に直したか/外に渡してはいけない項目に気づいたか/古い URL を使っている人への影響を書いたか

答えの例は `samples/openapi/exercise/answer` にあります。

## 参考教材

- OpenAPI Specification 公式
  - [仕様(英語)](https://spec.openapis.org/oas/)
  - [Learn OpenAPI(英語)](https://learn.openapis.org/)
- [OpenAPI Generator(英語)](https://openapi-generator.tech/)
