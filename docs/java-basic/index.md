---
roadmapId: java-basic
title: "Java 基礎"
stage: java
kind: must
level: 1
status: review
hours: 12
owner: "教育推進チーム"
prerequisites: []
# 例: prerequisites: [git, linux]
---

# Java 基礎

## このカリキュラムの位置づけ

Java 8 / 11 の既存案件と Java 21 / 25 の新規案件が混在します。

## 到達目標

Java Silver に合格できる理解があり、仕様書どおりのロジックを迷わず書ける。

- 詳細設計書の処理フローを、クラスとメソッドに分けて実装できる
- 例外を握りつぶさず、呼び出し元が判断できる形で扱える
- 金額・日付を、業務で誤差やずれが出ない型と API で扱える

## 前提知識

- 社内研修で Java の基本構文(変数と型、条件分岐、繰り返し、配列、メソッド、クラスの基本)を学び、JDK と IDE を使って簡単なプログラムを実行できること
- [動かす環境の準備](../setup)が済み、JDK 25 と IDE が入っていること(研修で使った JDK が古い場合は、入れ直す)。サンプルは Java 21 の案件でも使える書き方にしています

Java の書き方を最初から教えるカリキュラムではありません。Java を学んだことがなければ、先に社内研修か、参考教材の『スッキリわかるJava入門』で基本構文を学びます。

## レッスン

1. [クラス、インタフェース、継承](./01)
2. [検査例外と非検査例外](./02)
3. [コレクションとジェネリクス](./03)
4. [equals / hashCode](./04)
5. [java.time による日付処理](./05)
6. [金額計算は BigDecimal(double を使わない)](./06)

## 総合演習

受注明細の CSV(商品コード、単価、数量、受注日)を読み込み、月ごとの税込売上を集計するコマンドラインプログラムを作ります。

- **入力:** `samples/java-basic/exercise/` の `README.txt`(決まり)、`sales.csv`(Shift_JIS、見出しあり、不正な行を 5 行含む)と、JUnit が動く状態の Maven プロジェクト
- **成果物:** ソースコード、JUnit のテスト、実行結果
- **採点観点:** 金額が BigDecimal で正しく計算されているか/不正な行を例外で落とさずに報告しているか/日付を java.time で扱っているか/テストが境界値(月末・0 件・端数)を含むか

テストには JUnit と Maven を使います。このカリキュラムでは教えていないので、次の順で進めます。

1. レッスン 06 まで終えたら、[Maven / Gradle](../build/) のレッスン 01 と、[JUnit と自動テスト](../test/) のレッスン 01 を先に読みます
2. `samples/java-basic/exercise` で `mvn test` を動かし、はじめから入っているテスト 1 件が成功することを確かめます
3. 集計を作りながら、`SalesReportTest.java` に自分のテストを足します
4. 次のコマンドで、`sales.csv` を集計します

   ```bash
   mvn compile
   java -cp target/classes sales.SalesReport sales.csv
   ```

答えの例は `samples/java-basic/exercise/answer/` にあります。出力の例は、その中の `expected.txt` です。

## 参考教材

- 『スッキリわかるJava入門』
- Oracle認定 Java Silver
