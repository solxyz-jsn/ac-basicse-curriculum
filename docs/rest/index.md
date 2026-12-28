---
roadmapId: rest
title: "REST API 設計"
stage: api
kind: must
level: 2
status: review
hours: 7
owner: "教育推進チーム"
prerequisites: [spring-core, detail-design]
---

# REST API 設計

## このカリキュラムの位置づけ

API 仕様が曖昧だと、結合試験で手戻りが一気に出ます。

API は、作る人と使う人が違います。使う人は、別のチームや別の会社で、あなたのコードを見られません。しかも、一度使われ始めた API は、こちらの都合で変えられません。このカリキュラムでは、**使う人が、聞かずに正しく使えるか**を基準に、形を決めていきます。

## 到達目標

他チームが迷わず使える API を設計し、仕様書として残せる。

- URL とメソッドを、業務の言葉から決められる
- 失敗を、呼ぶ側のプログラムが見分けられる形で返せる
- 大量のデータと、通信のやり直しに耐える API にできる
- 使っている相手を壊さずに、API を変えられる

## 前提知識

- [Spring Boot 基礎](../spring-core/)(Controller、例外の共通化)
- [詳細設計](../detail-design/)(仕様の書き方)

サンプルは Spring Boot 4.2.1 で動かします(2026年12月時点)。全レッスンで、1 つのアプリを使います。

```bash
cd samples/rest
mvn -q package
java -jar target/app.jar
```

## レッスン

1. [リソース設計と URL](./01)
2. [ステータスコードの使い分け](./02)
3. [エラー形式(RFC 9457 Problem Details)](./03)
4. [ページング](./04)
5. [冪等性とバージョニング](./05)

## 総合演習

会議室の予約 API を設計し、仕様書を書きます。

- **入力:** `samples/rest/exercise/README.txt`(聞き取ったこと 7 つ)
- **成果物:** URL の一覧、登録の例、失敗の一覧、ページング、二重の予約の防ぎ方、日時の書き方をまとめた `api.txt`
- **採点観点:** 隣の人が `api.txt` だけを見て、4 つの場面のリクエストと返事を書けるか/時間の重なりと、入力の誤りを、違う番号と `code` で返しているか/返事が届かなかったときに、呼ぶ側が安心してやり直せるか/予約した人の番号を、リクエストから受け取っていないか/日時に時差が付いているか

答えの例は `samples/rest/exercise/answer/api.txt` にあります。

## 参考教材

- 『Web API: The Good Parts』
