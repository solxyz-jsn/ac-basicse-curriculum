---
roadmapId: spring-sec
title: "Spring Security"
stage: server
kind: must
level: 2
status: review
hours: 9
owner: "教育推進チーム"
prerequisites: [spring-core, rest]
---

# Spring Security

## このカリキュラムの位置づけ

認証まわりの設定ミスは、脆弱性診断での指摘に直結する。

しかも、設定ミスは**画面では正しく動いて見えます。** ログインもでき、ボタンも隠れています。穴があるのは、画面を通らずに URL を直接呼んだときです。このカリキュラムでは、`curl` で画面の外から呼び、守れているかを自分で確かめる習慣を付けます。

## 到達目標

要件どおりの認証・認可を、診断で指摘されない形で組める。

- ログインとログアウトで、セッションとクッキーがどう動くかを説明できる
- URL、処理、データの 3 か所で、権限を確かめられる
- CSRF の対策を、外してよい場合と、いけない場合を判断できる
- パスワードを、漏れても読まれにくい形で保存できる
- 会社の認証サーバーを使ったログインの流れを、図に描ける

## 前提知識

- [Spring Boot 基礎](../spring-core/)
- [REST API 設計](../rest/)(401、403、404 の使い分け)

サンプルは Spring Boot 4.2.1、Spring Security 7.2.1 で動かします(2026年12月時点)。

```bash
cd samples/spring-sec
mvn -q package          # 全レッスンをまとめて作る
cd 01 && java -jar target/app.jar
```

**ここで試す攻撃は、自分の PC の練習用アプリだけに行ってください。** 許可のないシステムに試すと、壊さなくても法律に触れることがあります。

## レッスン

1. [フォーム認証とセッション管理](./01)
2. [ロールによる認可](./02)
3. [CSRF 対策](./03)
4. [パスワードのハッシュ化(BCrypt)](./04)
5. [OAuth 2.0 / OIDC 連携(Entra ID、Keycloak)](./05)

## 総合演習

脆弱性診断で指摘された小さなアプリを直す。

- **入力:** `samples/spring-sec/exercise`(指摘 5 つ、直す前のアプリ、できたかを確かめるテスト 9 つ)
- **成果物:** テストがすべて通る `SecurityConfig` と `OrderController`。指摘ごとに、原因と直し方を 1 行で書いた表
- **採点観点:** 設定に書き忘れた URL が、使えない側に倒れているか/承認の権限を、画面ではなくサーバーで確かめているか/ほかの担当者の受注が、あることも分からないか/CSRF の対策を外していないか/パスワードがハッシュになっているか

答えの例は `samples/spring-sec/exercise/answer` にあります。

## 参考教材

- Spring Security リファレンス
