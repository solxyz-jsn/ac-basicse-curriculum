---
roadmapId: rdbms
title: "主要 RDBMS の違い"
stage: db
kind: rec
level: 2
status: review
hours: 6
owner: "教育推進チーム"
prerequisites: [sql, db-design, tx]
---

# 主要 RDBMS の違い

## このカリキュラムの位置づけ

Oracle の案件が多い現場では、PostgreSQL への移行案件も増えています。

SQL には標準がありますが、どの製品にも、標準にない書き方と、少しずつ違う動きがあります。書き方の違いは、動かせばエラーで分かります。怖いのは、**エラーにならずに、結果だけが変わるもの**です。ここでは、そこを中心に見ていきます。

::: info 動かして確かめたものと、説明書で確かめたもの
PostgreSQL の動きは、PostgreSQL 18 で実際に動かした結果です。Oracle、MySQL、SQL Server は、この教材の環境では動かしていません。公式の説明書を 2026年12月時点で読んで書きました。「まねる」と書いたサンプルは、PostgreSQL で似た動きを作ったものです。仕事で使うときは、案件と同じ製品、同じ版で確かめてください。
:::

## 到達目標

移行案件で、RDBMS 間の挙動差による不具合を事前に洗い出せる。

- 「すぐエラーになる違い」と「動くが結果が変わる違い」を分けられる
- 空文字、日時、番号、比べ方、鍵の違いから、起きる不具合を予想できる
- 予想した違いを見つけるための、試験データを用意できる

## 前提知識

- [SQL](../sql/)
- [DB 設計](../db-design/)
- [トランザクション](../tx/)

## レッスン

1. [Oracle(PL/SQL、シーケンス、空文字が NULL になる仕様)](./01)
2. [PostgreSQL](./02)
3. [MySQL](./03)
4. [SQL Server](./04)

## 総合演習

Oracle の SQL を 7 つ、PostgreSQL で動くように直し、違いを 2 つに分けます。

- **入力:** `samples/rdbms/exercise`(`README.txt`、`oracle.sql`、`setup.sql`)
- **成果物:** 直した `my.sql` と、「すぐエラーになる」「動くが結果が変わる」に分けた一覧、後のほうの見つけ方
- **採点観点:** 動いた SQL も疑ったか/空文字と NULL を、両方のデータで試したか/`||` の行に気づいたか/日時を範囲で書いたか/見つけ方が、人の目だけに頼っていないか

答えの例は `answer.sql` と `answer.txt` にあります。

## 参考教材

- 各 RDBMS の公式ドキュメント
  - [Oracle Database 19c SQL 言語リファレンス(英語)](https://docs.oracle.com/en/database/oracle/oracle-database/19/sqlrf/)
  - [PostgreSQL(英語)](https://www.postgresql.org/docs/)
  - [MySQL 8.4(英語)](https://dev.mysql.com/doc/refman/8.4/en/)
  - [SQL Server(英語)](https://learn.microsoft.com/en-us/sql/)
