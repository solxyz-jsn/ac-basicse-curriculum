---
roadmapId: ap-server
title: "Web / AP サーバ"
stage: infra
kind: must
level: 2
status: review
hours: 7
owner: "教育推進チーム"
prerequisites: [net, linux, servlet]
---

# Web / AP サーバ

## このカリキュラムの位置づけ

大規模案件では WebLogic や JBoss など商用 AP サーバも残ります。

利用者のリクエストは、Java のプログラムに届くまでに、いくつものサーバーを通ります。「画面が出ない」という電話は、そのどこで起きているのでしょうか。**どこまで届いたかが分かれば、見るログが決まります。** ここでは、途中のサーバーを自分で動かし、わざと壊して、出る番号とログを見ておきます。

## 到達目標

構成図を見て、リクエストが通る経路と設定ファイルの場所を答えられる。

- 502、503、504、413、404 が出たとき、どのサーバーが返したかを切り分けられる
- WAR を AP サーバーに置き、動かないときに、起動のログから原因を見つけられる
- 商用 AP サーバーの、管理サーバー、データソース、部品の優先順位の意味を説明できる
- 複数の AP に振り分けるとき、ログインが消えない構成を、止めたときの影響も含めて選べる

## 前提知識

- [ネットワーク](../net/)
- [Linux の基本](../linux/)
- [サーブレットと JSP](../servlet/)

## レッスン

1. [Apache / Nginx(リバースプロキシ)](./01)
2. [Tomcat と組込みサーバ](./02)
3. [WebLogic、JBoss EAP](./03)
4. [ロードバランサとセッション維持](./04)

## 総合演習

構成図と設定ファイルから、リクエストの道を書き、利用者からの 4 つの電話の原因を見つけます。

- **入力:** `samples/ap-server/exercise`(`README.txt` の構成と電話、`nginx.conf`、`check.sh`)
- **成果物:** 道の図(設定ファイルとログの場所を書き込む)、直した `nginx.conf`、原因の説明
- **採点観点:** `check.sh` の 3 つが全部 ○ になったか/設定のどの行かを言えたか/A の直し方で、1 台を止めたときの影響に触れたか/大きさの上限が、1 か所ではないことに気づいたか/D を、待つ時間の設定から説明できたか

答えの例は `samples/ap-server/exercise/answer` にあります。

## 参考教材

- 各製品の公式ドキュメント
  - [nginx(英語)](https://nginx.org/en/docs/)
  - [Apache HTTP Server 2.4](https://httpd.apache.org/docs/2.4/)
  - [Apache Tomcat 11(英語)](https://tomcat.apache.org/tomcat-11.0-doc/)
  - [WebLogic Server 14.1.2(英語)](https://docs.oracle.com/en/middleware/fusion-middleware/weblogic-server/14.1.2/)
  - [WildFly(英語)](https://docs.wildfly.org/)(JBoss EAP の元になっているもの)
