---
roadmapId: jvm
title: "JVM と性能"
stage: java
kind: rec
level: 3
status: seed
hours: null
owner: ""
prerequisites: []
---

# JVM と性能

## このカリキュラムの位置づけ

本番の OutOfMemoryError やハングは中堅に回ってくる。

## 到達目標

本番障害でダンプを取得・解析し、原因の当たりを付けられる。

<!-- TODO: 到達目標を「〜できる」で終わる観察可能な行動 2〜4 個に分解する -->

## 前提知識

- TODO: 先に終えておくカリキュラム(frontmatter の prerequisites にも roadmapId で書く)

## レッスン

1. [ヒープ構造と GC(G1、ZGC)](./01)
2. [メモリリークの典型](./02)
3. [スレッドダンプとヒープダンプの解析](./03)
4. [Java Flight Recorder](./04)
5. [JVM オプションの設計](./05)

## 総合演習

TODO: 現場の業務を模した課題を 1 つ。入力・期待する成果物・採点観点を書く。

## 参考教材

- 『Javaパフォーマンス』(O'Reilly)
