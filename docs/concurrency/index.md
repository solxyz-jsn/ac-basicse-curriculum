---
roadmapId: concurrency
title: "並行処理"
stage: java
kind: rec
level: 3
status: seed
hours: null
owner: ""
prerequisites: []
---

# 並行処理

## このカリキュラムの位置づけ

バッチの並列化と、スレッドセーフでない共有オブジェクトによる本番障害が典型。

## 到達目標

並行処理に起因する再現しにくい不具合を、コードから疑える。

<!-- TODO: 到達目標を「〜できる」で終わる観察可能な行動 2〜4 個に分解する -->

## 前提知識

- TODO: 先に終えておくカリキュラム(frontmatter の prerequisites にも roadmapId で書く)

## レッスン

1. [synchronized とロック](./01)
2. [ExecutorService、CompletableFuture](./02)
3. [仮想スレッドの使いどころ](./03)
4. [スレッドセーフでないクラス(SimpleDateFormat など)](./04)

## 総合演習

TODO: 現場の業務を模した課題を 1 つ。入力・期待する成果物・採点観点を書く。

## 参考教材

- 『Java並行処理プログラミング』
