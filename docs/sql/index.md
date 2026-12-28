---
roadmapId: sql
title: "SQL"
stage: db
kind: must
level: 1
status: review
hours: 6
owner: "教育推進チーム"
prerequisites: []
---

# SQL

## このカリキュラムの位置づけ

設計書に SQL が載っている現場も多く、読めないと詳細設計が読めません。

業務システムのデータはほぼすべて RDB にあり、帳票・画面・バッチの多くは「どの行を、どうまとめて取り出すか」で決まります。このカリキュラムでは、受注管理の小さな DB(顧客・商品・受注・受注明細)を題材に、集計帳票レベルの SELECT と、データを安全に書き換える手順を学びます。

DB は PostgreSQL 18 を Docker で動かします(2026年12月時点)。各レッスンの SQL と実行結果は `samples/sql/lessons/` にあり、CI で実際に実行して結果を確かめています。Oracle Database など他の DB との違いは、各レッスンの「現場では」で扱います。

## 到達目標

集計帳票レベルの SQL を、テストデータで検証しながら書ける。

- 結合・集約・サブクエリを組み合わせて、月別・顧客別の集計を書ける
- ウィンドウ関数で、累計・順位・グループごとの最新 1 件を求められる
- UPDATE / DELETE を、対象件数を確かめてからトランザクションの中で実行できる
- NULL を含むデータで、条件や集計の結果がどう変わるかを予測し、正しく書ける

## 前提知識

- 特になし。コマンドの実行に [Docker](../setup)を使います

始める前に、`samples/sql` で練習用の DB を起動しておきます。`db/` の SQL で表とデータが作られ、`lessons/` の SQL をコンテナの中から実行できます。

```bash
cd samples/sql
docker run -d --name sql-practice \
  -e POSTGRES_USER=app -e POSTGRES_PASSWORD=app -e POSTGRES_DB=shop \
  -v "$PWD/db:/docker-entrypoint-initdb.d" -v "$PWD/lessons:/lessons" \
  postgres:18-alpine

# ファイルの SQL を実行する
docker exec sql-practice psql -U app -d shop -f /lessons/01/select.sql

# 対話で SQL を打つ(終了は \q)
docker exec -it sql-practice psql -U app -d shop
```

データを最初の状態に戻したいときは、`docker rm -f sql-practice` で消してから、もう一度 `docker run` します。

## レッスン

1. [SELECT、JOIN、集約、サブクエリ](./01)
2. [ウィンドウ関数](./02)
3. [INSERT / UPDATE / DELETE](./03)
4. [NULL の扱い](./04)

## 総合演習

**題材:** 月次の顧客別売上帳票。

**入力:** 練習用の DB(`samples/sql/db`)。

**作るもの:**

1. 2025 年 1〜3 月の、顧客別・月別の売上(取消を除く)。受注のない月は 0 円で出し、顧客名と月で並べます。店頭販売(顧客なし)は「店頭販売」という 1 行にまとめます
2. 各顧客の 3 月末時点の累計売上と、累計売上の順位
3. 1 と 2 の結果を確かめるためのテストデータの追加(INSERT)。月末日・取消・店頭販売・メールアドレス未登録の顧客を含め、手計算した期待値と一致することを示します。追加は ROLLBACK で取り消せる形にします

**採点観点:**

- 受注のない顧客・月が結果から消えていません(LEFT JOIN と COALESCE)
- 明細との結合で受注件数が膨らんでいません
- NULL の顧客を `NOT IN` や `=` で扱っていません
- 期待値を SQL とは別に手計算で求め、結果と突き合わせています

## 参考教材

- 『スッキリわかるSQL入門』
- 『達人に学ぶSQL徹底指南書』
- PostgreSQL 文書(日本語訳):「SQL コマンド」「ウィンドウ関数」の章
