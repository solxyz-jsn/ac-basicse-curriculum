---
roadmapId: docker
title: "コンテナ"
stage: infra
kind: rec
level: 2
status: review
hours: 6
owner: "教育推進チーム"
prerequisites: [linux, net, sql]
---

# コンテナ

## このカリキュラムの位置づけ

ローカルの開発環境を揃えるだけでも、新人の立ち上がりが速くなります。

「手順書のとおりにやったのに、自分の PC だけ動かない」。Java の版、DB の設定、前に入れたもの。PC は 1 台ずつ違います。コンテナは、**動かすのに要るもの一式を箱に入れて、箱ごと渡す**仕組みです。このサイトの練習でも、DB や Linux のサーバーを、コンテナで動かしてきました。ここでは、その箱を自分で作る側になります。

## 到達目標

アプリと DB を含む開発環境を、コマンド1つで立ち上げられるようにできる。

- 動かすのに要るものだけを入れた、小さく安全な箱を作れる
- 複数の箱を、正しい順番で始め、データを残せる
- 「終わってください」が届く箱にし、止めずに入れ替わる理由を説明できる
- Kubernetes が要る現場と、要らない現場を分けて話せる

## 前提知識

- [Linux の基本](../linux/)
- [ネットワーク](../net/)
- [SQL](../sql/)

## レッスン

1. [Dockerfile とマルチステージビルド](./01)
2. [Docker Compose](./02)
3. [ECS / Fargate](./03)
4. [Kubernetes(必要な現場だけ)](./04)

## 総合演習

34 ページの環境構築の手順書を、コマンド 1 つに置き換えます。

- **入力:** `samples/docker/exercise`(`README.txt`、うまく動かない `compose.yaml`、`schema.sql`、`check.sh`)
- **成果物:** 直した `compose.yaml`、1 ページの手順書、4 つの困りごとの原因の説明
- **採点観点:** `check.sh` の 4 つが全部 ○ になったか/手順書だけで、はじめての人が動かせるか/パスワードの置き場所を説明したか/データを消す操作に、注意を書いたか

答えの例は `samples/docker/exercise/answer` にあります。

## 参考教材

- 『Docker/Kubernetes 実践コンテナ開発入門』
- [Docker のドキュメント(英語)](https://docs.docker.com/)
