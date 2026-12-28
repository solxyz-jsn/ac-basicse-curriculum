---
roadmapId: test
title: "JUnit と自動テスト"
stage: java
kind: must
level: 1
status: review
hours: 8
owner: "教育推進チーム"
prerequisites: [java-basic, build]
---

# JUnit と自動テスト

## このカリキュラムの位置づけ

SIer の単体試験は Excel とスクリーンショットの証跡文化が根強いです。自動テストのレポートを証跡として認めてもらうことが、工数削減の最大の入口になります。

このカリキュラムでは、受注・請求を扱う小さな Maven プロジェクトを題材に、テストを書き、外部依存を切り離し、カバレッジを測り、DB を含めて確かめるところまでを通して学びます。題材のクラス(`Price`、`BillingTerms` など)は「Java 基礎」のレッスンで作ったものを使います。

## 到達目標

C1 カバレッジ目標を自動テストで満たし、レポートを証跡として出せる。

- JUnit と AssertJ で、テスト仕様書のケース ID と対応づいた単体テストを書ける
- メール送信や現在時刻など、テストのたびに結果が変わる部分を Mockito と `Clock` で切り離してテストできる
- JaCoCo で C0 / C1 カバレッジを計測し、未実行の分岐から足りないテストケースを見つけられる
- SQL を含む処理を、本番と同じ種類の DB を使った自動テストで確かめられる

## 前提知識

- 「Java 基礎」の内容(`record`、例外、`java.time`、`BigDecimal`)
- Maven で依存ライブラリを追加し、`mvn test` を実行できること(「Maven / Gradle」)
- レッスン 05 では [Docker](../setup) が動くこと

テストケースの洗い出し方(同値分割、境界値など)は「テスト工程と技法」で扱います。このカリキュラムは、洗い出したケースを自動テストにする側を扱います。

## レッスン

1. [JUnit 5、AssertJ](./01)
2. [Mockito によるモック](./02)
3. [パラメタライズドテスト](./03)
4. [カバレッジ計測(JaCoCo)と C0 / C1](./04)
5. [Testcontainers で DB を含むテスト](./05)

レッスンのコードは、2026年12月時点の次の版で動かして確かめています: Java 25、JUnit 6.1.3、AssertJ 3.27.7、Mockito 5.25.0、JaCoCo 0.8.16、Testcontainers 2.0.5、PostgreSQL 18、Maven Surefire 3.7.0。

## 総合演習

請求締め処理の単体テストと DB テストを作り、レポート一式を証跡として提出します。

- **お題:** 取引先ごとの締め日(`BillingTerms`)で、締め日までの未請求の受注を集計して請求を作る `InvoiceIssuer` を実装します。受注は `OrderRepository`(JDBC、PostgreSQL)から読み、今日の日付は `Clock` から取ります。締め日でない取引先には何もしません
- **入力:** 仕様メモ(締め日 99 は月末、税額は請求単位で 1 回だけ切り捨て、受注 0 件の取引先には請求を作らない)と、テストケース ID を振ったテスト仕様書の雛形
- **成果物:** ソースコードとテストコード、`mvn clean verify` の実行ログ、Surefire の XML レポート、JaCoCo の HTML レポート
- **採点観点:** テスト名からケース ID と内容が読み取れるか/`InvoiceIssuer` のテストで `Clock` と `OrderRepository` を差し替え、今日の日付に依存していないか/月末・うるう年・0 件・端数の境界が入っているか/JaCoCo の分岐網羅率 80% のルールで `mvn clean verify` が成功するか/未実行の分岐について、テストを足したか、足さない理由を説明できるか/`OrderRepository` のテストを PostgreSQL のコンテナで実行しているか

## 参考教材

- JUnit 公式ユーザーガイド(JUnit 5 / 6 共通の Jupiter API)
- AssertJ、Mockito、JaCoCo、Testcontainers の公式ドキュメント
- 『テスト駆動開発』(Kent Beck)
