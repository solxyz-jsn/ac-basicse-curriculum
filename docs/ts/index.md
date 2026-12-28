---
roadmapId: ts
title: "TypeScript"
stage: web
kind: rec
level: 2
status: review
hours: 5
owner: "教育推進チーム"
prerequisites: [js, openapi]
---

# TypeScript

## このカリキュラムの位置づけ

SPA を採る案件では事実上の前提です。

JavaScript は、名前を書き間違えても、文字と数を足しても、止まらずに動きます。間違いは、利用者の画面で見つかります。TypeScript は、JavaScript に**型**を書き足したものです。Java のコンパイルと同じように、動かす前に間違いを教えます。画面が増え、書く人が増えるほど、効いてきます。

## 到達目標

API 仕様から型を起こし、型エラーのないフロントを書ける。

- 型のエラーを読み、値を間違えたのか、型の書き方が足りないのかを見分けられる
- 「ありえない状態」を、型で作れないようにできる
- API の仕様書から型を作り、外から来た値を、使う前に確かめられる
- 設定の厳しさを選び、理由を言える

## 前提知識

- [JavaScript](../js/)
- [OpenAPI](../openapi/)(3 本目のレッスンで、仕様書から型を作ります)

サンプルは Node.js と TypeScript 7.1.2 で確かめました(2026年12月時点)。サイトのリポジトリの一番上で `npm ci` を動かすと、TypeScript も入ります。Node.js は、22.18 以降を使います(`.ts` のファイルをそのまま動かすため)。

## レッスン

1. [型注釈と型推論](./01)
2. [ユニオン型と型の絞り込み](./02)
3. [API のレスポンス型の定義](./03)
4. [tsconfig の主要オプション](./04)

## 総合演習

動いている JavaScript に型を付け、隠れていた誤りを見つけます。

- **入力:** `samples/ts/exercise`(`README.txt`、`stock.js`、`check.sh`)
- **成果物:** 型を付けた `stock.ts` と、見つかった誤り 4 つが画面で何を起こしていたかを書いた `memo.txt`
- **採点観点:** `check.sh` が全部 ○ になったか/`any` や `as` で黙らせていないか/在庫の型を手で書かず、仕様書から作ったか/誤りを、利用者に見える言葉で説明したか/型では見つからない誤りに気づいたか

答えの例は `samples/ts/exercise/answer` にあります。

## 参考教材

- [TypeScript 公式ハンドブック(英語)](https://www.typescriptlang.org/docs/handbook/intro.html)
- 『プロを目指す人のためのTypeScript入門』
