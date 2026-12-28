---
roadmapId: spring-core
title: "Spring Boot 基礎"
stage: server
kind: must
level: 1
status: review
hours: 14
owner: "教育推進チーム"
prerequisites: [java-basic, test, build, servlet]
---

# Spring Boot 基礎

## このカリキュラムの位置づけ

4.x 系が最新です。3.5 系は2026年6月に OSS サポートが終了しています。

Java の業務システムで、いちばんよく使われる土台です。書く量が少ない分、**見えないところで何が起きているか**が分かりにくくなっています。動いているうちは困りませんが、起動しない、設定が効かない、というときに手が止まります。このカリキュラムでは、Spring Boot が代わりにしていることを、1 つずつ目に見える形にします。

## 到達目標

設計書から、画面と API を持つ CRUD アプリを1本作り切れる。

- クラスの間の依存をコンストラクタで受け取り、テストで差し替えられる
- 起動に失敗したときのメッセージから、足りない Bean や設定を特定できる
- 環境ごとに違う値を、コードを変えずに切り替えられる
- 入力の誤り、業務の断り、予想外の失敗を分けて返せる
- 動いているアプリの状態を、外から確かめられる

CRUD は、登録(Create)、参照(Read)、更新(Update)、削除(Delete)の頭文字です。

## 前提知識

- [Java 基礎](../java-basic/)(インタフェース、例外、record)
- [JUnit と自動テスト](../test/)
- [Maven / Gradle](../build/)
- [Servlet と HTTP の仕組み](../servlet/)。Spring MVC は、この上で動いています

サンプルは Spring Boot 4.2.1 と Java 25 で動かしています(2026年12月時点)。初めて動かすときは、Maven Central からライブラリーをダウンロードします。次のコマンドで、全レッスンのアプリができます。

```bash
cd samples/spring-core && mvn package
```

DB はまだ使わず、データはメモリーに持ちます。アプリを止めると、登録したものは消えます。

## レッスン

1. [DI / IoC と Bean](./01)
2. [自動構成の仕組み](./02)
3. [プロファイルと外部設定](./03)
4. [Spring MVC(@Controller、@RestController)](./04)
5. [Bean Validation](./05)
6. [例外ハンドリングの共通化](./06)
7. [Actuator](./07)

## 総合演習

設計書 DD-21「得意先を管理する」から、API と一覧画面を持つアプリを作ります。

- **入力:** `samples/spring-core/exercise/design.txt`(設計書)と、起動するだけのアプリ
- **成果物:** 設計書のとおりに動くアプリ。テストがすべて通ること
- **採点:** 次のコマンドで確かめます。はじめは、19 件のうち 18 件が失敗します

  ```bash
  cd samples/spring-core/exercise && mvn test
  ```

- **採点観点:** 業務の決まりが Controller ではなく、API と画面の両方から使える場所にあるか/「同じコードがないかを調べてから登録する」間に、ほかの人が割り込めないか/上限の金額がコードに直接書かれていないか/予想外の失敗で、中身が利用者に見えないか

答えの例は `samples/spring-core/exercise/answer/` にあります。

## 参考教材

- Spring 公式 Guides
- 『Spring徹底入門 第2版』
