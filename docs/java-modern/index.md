---
roadmapId: java-modern
title: "モダン Java"
stage: java
kind: must
level: 2
status: review
hours: 8
owner: "教育推進チーム"
prerequisites: [java-basic]
---

# モダン Java

## このカリキュラムの位置づけ

新規案件は LTS の 21 / 25 が前提です。古い書き方のままだとレビューで止まります。

どのレッスンでも、同じ処理を Java 8 の書き方と新しい書き方で並べ、出力が同じことを確かめます。新しい書き方を覚えることより、**書き換えても挙動が変わっていないと言えること**を大事にします。

## 到達目標

Java 8 時代のコードを、挙動を変えずにモダンな構文へ書き換えられる。

- for 文と null 判定で書かれた処理を、Stream と Optional で書き直せる
- 値を運ぶクラスと区分による分岐を、record、sealed、switch 式で書き直せる
- 書き換えで挙動が変わる箇所(並び順、変更できるリスト、equals、末尾の改行)を見つけられる
- 仮想スレッドが効く処理と効かない処理を見分けられる

## 前提知識

- [Java 基礎](../java-basic/)を終えていること
- JDK 25(サンプルは JDK 25 で動かしています。Java 21 の案件でも使える書き方です)
- レッスン 06 だけ、JDK 21 との違いを見るために Docker を使います

## レッスン

1. [ラムダと Stream API](./01)
2. [Optional](./02)
3. [var、record、sealed](./03)
4. [switch 式とパターンマッチ](./04)
5. [テキストブロック](./05)
6. [仮想スレッド(Java 21〜)](./06)

案件の Java のバージョンによって、使えるものが変わります。次の一覧は、`javac --release` で 1 つ前のバージョンではエラーになることを確かめたものです。

<<< ../../samples/java-modern/versions/versions.out{txt}

## 総合演習

出荷案内を作る Java 8 のプログラムを、出力を 1 文字も変えずに、新しい書き方へ書き換えます。

- **入力:** `samples/java-modern/exercise/Main.java`(動く状態のコード)と、その出力 `expected.txt`
- **成果物:** 書き換えた `Main.java` と、レビュアーに渡すメモ(どこを変えたか、変えなかったところとその理由、挙動が変わりそうになった箇所)
- **確かめ方:** `exercise` をコピーした場所で書き換え、次のコマンドで何も表示されなければ、出力は同じです

  ```bash
  java Main.java | diff expected.txt -
  ```

- **採点観点:** 出力が同じか/for 文、null 判定、switch 文、文字列の連結、値を運ぶクラスを書き換えているか/1 つずつ書き換えて、そのたびに確かめたか/無理に Stream や Optional にして、かえって読みにくくしていないか

<details>
<summary>挙動が変わりやすい箇所(自分で試してから開く)</summary>

- **得意先ごとの集計:** 入れ物を指定せずに `groupingBy` を使うと、得意先の並び順が変わります
- **メールの宛先:** `toList()` で返すと、呼び出し側の `add` が `UnsupportedOperationException` になります
- **重複の判定:** 元の `equals` は、出荷番号の大文字と小文字を区別しません。record にすると全項目で比べるので、5 件が 6 件になります
- **案内の文面:** テキストブロックの閉じる引用符を別の行に置くと、末尾に改行が増えます

書き換えの例は `samples/java-modern/exercise/answer/Main.java` にあります。正解は 1 つではありません。

</details>

## 参考教材

- 『プロになるためのJava』
- OpenJDK の JEP 一覧
