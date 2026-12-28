---
roadmapId: static
title: "静的解析とコード品質"
stage: quality
kind: rec
level: 2
status: review
hours: 5
owner: "教育推進チーム"
prerequisites: [build, review, cicd]
---

# 静的解析とコード品質

## このカリキュラムの位置づけ

コーディング規約のレビューを人がやるのは時間の無駄。

「import に * を使わないでください」「{ } を付けてください」。レビューの指摘がこれで埋まると、「この計算は仕様と違います」が見落とされます。**決まりを守っているかは機械に、意味が合っているかは人に**。この分け方を、道具の設定にするところまで行います。

## 到達目標

規約違反をレビューではなく CI で止める仕組みを作れる。

- Checkstyle、SpotBugs、PMD が見つけるものの違いを、実際の結果で説明できる
- 古い指摘が大量にあるシステムに、開発を止めずに検査を入れられる
- 書式の変更と、仕様の変更を分けて、履歴を読める形に保てる
- 規約の文書を、機械、書式、人の 3 つに分け、機械の分を設定にできる

## 前提知識

- [ビルドツール](../build/)
- [コードレビュー](../review/)
- [CI / CD](../cicd/)

## レッスン

1. [Checkstyle、SpotBugs、PMD](./01)
2. [SonarQube](./02)
3. [フォーマッタの統一](./03)
4. [コーディング規約の機械化](./04)

## 総合演習

文書のコーディング規約を、機械の決まりにして、導入の計画を立てます。

- **入力:** `samples/static/exercise`(`README.txt`、`kiyaku.txt`、`Bad.java`、`Good.java`、`check.sh`)
- **成果物:** 規約を 3 つに分けた表、`checkstyle.xml`、古い指摘 1,200 件への対応を含む導入の計画
- **採点観点:** `check.sh` が全部 ○ になったか/正しいコード(`Good.java`)で鳴らないか/字下げを、人にも Checkstyle にも数えさせていないか/古い指摘を一度に直す計画になっていないか

答えの例は `samples/static/exercise/answer` にあります。

## 参考教材

- 各ツール公式ドキュメント
  - [Checkstyle(英語)](https://checkstyle.org/)
  - [PMD(英語)](https://docs.pmd-code.org/latest/)
  - [SpotBugs](https://spotbugs.readthedocs.io/ja/latest/)
  - [SonarQube(英語)](https://docs.sonarsource.com/sonarqube-server/)
