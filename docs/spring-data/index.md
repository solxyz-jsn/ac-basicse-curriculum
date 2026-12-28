---
roadmapId: spring-data
title: "データアクセス(MyBatis / JPA)"
stage: server
kind: must
level: 2
status: review
hours: 9
owner: "教育推進チーム"
prerequisites: [sql, spring-core, tx]
---

# データアクセス(MyBatis / JPA)

## このカリキュラムの位置づけ

国内 SIer では MyBatis の採用が多いです。両方を読めるようにしておきます。

どの方式でも、DB に届くのは SQL です。違うのは、**SQL を自分で書くか、道具に作らせるか**だけです。「この 1 行で、どんな SQL が、何回出るか」を説明できれば、どの方式の案件に入っても困りません。このカリキュラムでは、すべてのレッスンで、発行された SQL をログで見ます。

## 到達目標

既存案件の方式に合わせてデータアクセス層を書き、発行される SQL を説明できる。

- MyBatis の XML に、条件が増減する検索を安全に書ける
- JPA で、いつ SQL が出て、いつ保存されるかを説明できる
- ログから N+1 問題を見つけ、直せる
- 処理の性質から、方式を選ぶ理由を言える

## 前提知識

- [SQL](../sql/)
- [Spring Boot 基礎](../spring-core/)
- [トランザクションと排他](../tx/)(楽観ロック、`@Transactional`)

サンプルは Spring Boot 4.2.1、MyBatis 3.5.19、Hibernate 7.4.18、Doma 3.16.1、PostgreSQL 18 で動かします(2026年12月時点)。どのアプリも、起動するたびに表を作り直し、SQL をログに出して終わります。

```bash
cd samples/spring-data
bash ../db-lab/run.sh up        # 練習用の DB を動かす
mvn -q package                  # 全レッスンをまとめて作る
cd 01 && java -jar target/app.jar
```

## レッスン

1. [MyBatis(Mapper XML、動的 SQL)](./01)
2. [Spring Data JPA / Hibernate](./02)
3. [Doma2、JdbcClient](./03)
4. [N+1 問題](./04)
5. [ORM を使わない判断](./05)

## 総合演習

受注の一覧の検索と、出荷の登録を、MyBatis で作ります。

- **入力:** `samples/spring-data/exercise`(画面からの要望、Mapper の形、できたかを確かめるテスト 8 つ)
- **成果物:** テストがすべて通る `OrderMapper.xml`。検索の SQL と、その SQL にした理由を 3 行で書いたもの
- **採点観点:** 条件がないときも SQL が壊れないか/値をすべて `#{ }` で渡しているか/一覧の件数が増えても、SQL が 1 回か/明細のない受注が消えていないか/`%` の扱いを決めたか/出荷の更新が 0 件のときに、呼ぶ側が気づけるか

答えの例は `samples/spring-data/exercise/answer` にあります。

## 参考教材

- MyBatis 公式ドキュメント
- Spring Data JPA リファレンス
