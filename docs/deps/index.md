---
roadmapId: deps
title: "依存ライブラリと EOL 管理"
stage: quality
kind: rec
level: 2
status: review
hours: 5
owner: "教育推進チーム"
prerequisites: [build, sec, cicd]
---

# 依存ライブラリと EOL 管理

## このカリキュラムの位置づけ

保守期間が長い SIer 案件では、Java・Spring・OS のサポート切れが必ず来ます。

自分で書いたプログラムは、変えなければ変わりません。ところが、**何も変えていないのに、危なくなる**ことがあります。使っている部品に、後から欠陥が見つかるからです。そのとき「うちは使っていますか」に、その日のうちに答えられるでしょうか。期限が切れる前に、直す時間とお金を用意できるでしょうか。ここでは、その準備をします。

## 到達目標

担当システムの EOL 一覧を作り、更新計画を顧客に提案できる。

- 自分のシステムが使う部品を全部並べ、ある部品がどこから来たかを言える
- 自動で来る更新を、すぐ、まとめて、計画して、の 3 つに分けられる
- 脆弱性の報告を読み、直すか、期限を決めて見送るかを、理由付きで判断できる
- 期限から逆に数えて、始める時期を決め、専門外の人に説明できる

## 前提知識

- [ビルドツール](../build/)
- [Web セキュリティ](../sec/)
- [CI / CD](../cicd/)

## レッスン

1. [SBOM](./01)
2. [Dependabot / Renovate](./02)
3. [OWASP Dependency-Check](./03)
4. [Java、Spring、OS のサポート期限の把握](./04)

## 総合演習

架空の在庫システムの期限の一覧を作り、3 年間の更新計画を、お客さんの部長に提案します。

- **入力:** `samples/deps/exercise`(`README.txt`、`system.csv`、`list.sh`)と、期限の表 `samples/deps/04/eol.csv`
- **成果物:** 期限の一覧(出典と、確かめた日を付ける)、3 年間の更新計画、部長に渡す 1 枚の提案
- **採点観点:** 切れているものを隠さずに書いたか/順番に理由があるか/繁忙期を外したか/間に合わないものに、それまでの守り方を書いたか/「危険です」ではなく、相手の仕事に起きることで書いたか

答えの例は `samples/deps/exercise/answer` にあります。

## 参考教材

- 各プロダクトのサポートポリシー
  - [Spring のサポート](https://spring.io/projects/spring-boot#support)
  - [Oracle Java SE サポート・ロードマップ](https://www.oracle.com/jp/java/technologies/java-se-support-roadmap.html)
  - [PostgreSQL のバージョン管理の方針(英語)](https://www.postgresql.org/support/versioning/)
- [endoflife.date(英語)](https://endoflife.date/)(いろいろな製品の期限をまとめた、有志のサイト)
