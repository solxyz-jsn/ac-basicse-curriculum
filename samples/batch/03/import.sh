#!/usr/bin/env bash
# cron やジョブスケジューラから呼ぶ起動用のスクリプトの例(このままでは動かない。場所は架空)
# 環境変数も、今いるフォルダも、ログインしたときとは違う。だから全部、ここで決める
export JAVA_HOME=/opt/java
export PATH=$JAVA_HOME/bin:/usr/bin:/bin
export LANG=ja_JP.UTF-8
cd /opt/batch || exit 8

# 業務日付は、日付更新のジョブが書くファイルから読む。date コマンドは使わない
date=$(cat /opt/batch/conf/business-date) || exit 8

java -jar app.jar job=import date="$date" file="/data/in/orders-$date.csv"
exit $?    # アプリの終了コードを、そのまま返す
