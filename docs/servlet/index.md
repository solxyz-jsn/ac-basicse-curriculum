---
roadmapId: servlet
title: "Servlet と HTTP の仕組み"
stage: server
kind: must
level: 1
status: review
hours: 7
owner: "教育推進チーム"
prerequisites: [java-basic, net]
---

# Servlet と HTTP の仕組み

## このカリキュラムの位置づけ

Spring Boot も中身は Servlet コンテナです。ここを知らないとトラブルに弱くなります。

Spring を使えば、Servlet を直接書くことはほとんどありません。それでも、「別の人の名前が画面に出た」「急にログアウトされた」「画面が真っ白で、エラーもない」といった障害は、Servlet の層で起きます。ここでは Spring なしで小さなアプリを動かし、その層を自分の目で見ます。

## 到達目標

Spring の裏で何が起きているかを、リクエスト1件の流れで説明できる。

- リクエストが届いてから返事が出るまでに、Tomcat と自分のコードのどちらが何をするかを説明できる
- 複数の人が同時に使っても混ざらないコードを書ける
- セッションと Cookie の役割の違いから、「ログアウトされる」原因を絞り込める
- フィルタを書いて、ログインの確認や記録を、すべての画面に共通でかけられる
- javax から jakarta への移行で、書き換えるものと残すものを見分けられる

## 前提知識

- [Java 基礎](../java-basic/)(クラス、継承、例外)
- [ネットワーク基礎](../net/)の HTTP のレッスン(メソッド、ステータスコード、ヘッダー)
- JDK 25、Maven、`curl`。Windows では、[WSL の Ubuntu](../setup) で動かします

はじめに 1 回だけ、Tomcat の部品(jar)を集めます。

```bash
cd samples/servlet && mvn package
```

`target/lib` に 2 つの jar が入ります。アプリは 1 つのファイルなので、コンパイルせずにそのまま起動できます。

```bash
java -cp "target/lib/*" 01/App.java
```

「起動しました」と出たら、**別のターミナル**から `curl` を打ちます。止めるときは `Ctrl + C` です。8080 番が使われているときは、`PORT=8081 java -cp "target/lib/*" 01/App.java` のように変えます。

## レッスン

1. [リクエストとレスポンスのライフサイクル](./01)
2. [セッションと Cookie](./02)
3. [フィルタ](./03)
4. [javax から jakarta への名前空間移行](./04)

## 総合演習

ログインの必要な受注一覧を、Servlet だけで作ります。

- **入力:** `samples/servlet/exercise/App.java`。ログイン画面の表示だけができています
- **画面の仕様**
  - `GET /orders`: ログインした人の名前と、受注の一覧を出します
  - `POST /orders`: 得意先と金額を登録し、`/orders` へ移します。空の得意先や、1 以上の整数でない金額は 400 にし、入力した値を残します
  - `POST /login`: 正しければ `/orders` へ移します。違えば 401 です
  - `POST /logout`: その人のセッションだけを終わらせます
  - ログインしていない人は、`/login` のほかを開けません
- **成果物:** 完成した `App.java`
- **採点:** アプリを起動したまま、別のターミナルで次のコマンドを動かすと、10 項目を確かめられます。はじめはすべて NG になります

  ```bash
  cd samples/servlet/exercise && java Check.java
  ```

  登録した受注は残るので、もう一度採点するときは、アプリを起動し直します

- **採点観点:** 自動の採点がすべて OK か/ログインの確認を、各 Servlet ではなく 1 か所に書いているか/「ログインが要る画面」を並べるのではなく、「要らない画面」だけを例外にしているか/利用者の値を、Servlet のフィールドに置いていないか

答えの例は `samples/servlet/exercise/answer/` にあります。

## 参考教材

- Jakarta Servlet 仕様の概要
