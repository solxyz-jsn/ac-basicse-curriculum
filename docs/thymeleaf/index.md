---
roadmapId: thymeleaf
title: "サーバ描画(Thymeleaf / JSP)"
stage: web
kind: must
level: 1
status: review
hours: 7
owner: "教育推進チーム"
prerequisites: [html-css, servlet, spring-core]
---

# サーバ描画(Thymeleaf / JSP)

## このカリキュラムの位置づけ

SIer の業務システムは今もサーバ側で HTML を組み立てる構成が多いです。

画面を作る方法には、大きく 2 つあります。サーバーで HTML を完成させて送る方法と、JavaScript がデータを受け取って画面を組み立てる方法です。業務システムの入力画面では、前者が今も広く使われています。新しく作るときは Thymeleaf、古い案件を直すときは JSP に出会います。このカリキュラムで、両方を読めるようにします。

## 到達目標

Spring MVC と組み合わせて、入力・確認・完了の画面遷移を実装できる。

- データから HTML を組み立て、利用者が入れた文字を安全に表示できる
- 共通の部分を 1 か所にまとめ、画面ごとの中身だけを書ける
- 誤りの説明と、入力した値を残した画面を返せる
- JSP の画面を読み、同じ内容を Thymeleaf で書ける

## 前提知識

- [HTML / CSS](../html-css/)(フォーム、`label`)
- [Servlet と HTTP の仕組み](../servlet/)(セッション、リダイレクト)
- [Spring Boot 基礎](../spring-core/)(Controller、Bean Validation)

サンプルは Spring Boot 4.2.1、Thymeleaf 3.1 と Java 25 で動かしています(2026年12月時点)。次のコマンドで、全レッスンのアプリができます。

```bash
cd samples/thymeleaf && mvn package
```

## レッスン

1. [Thymeleaf の式と属性](./01)
2. [レイアウトの共通化](./02)
3. [フォームとバリデーションエラーの表示](./03)
4. [JSP / JSTL の読解](./04)

## 総合演習

設計書 DD-22「得意先を登録する画面」から、入力、確認、完了の 3 画面を作ります。

- **入力:** `samples/thymeleaf/exercise/design.txt`(設計書)と、登録の処理(`CustomerService`)だけがあるアプリ
- **成果物:** 設計書のとおりに動く画面。テストがすべて通ること
- **採点:** 次のコマンドで確かめます。はじめは、13 件すべてが失敗します

  ```bash
  cd samples/thymeleaf/exercise && mvn test
  ```

- **採点観点:** 誤りがあったとき、入力した値が残っているか/確認画面から送られた値を、もう一度確かめているか/完了画面を再読み込みしても、2 件目が登録されないか/共通の帯を、画面ごとに写していないか/キーボードだけで、入力から完了まで進めるか(自分で動かして確かめる)

答えの例は `samples/thymeleaf/exercise/answer/` にあります。

## 参考教材

- Thymeleaf 公式チュートリアル
