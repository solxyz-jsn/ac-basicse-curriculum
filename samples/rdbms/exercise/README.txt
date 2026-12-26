総合演習  Oracle の SQL を、PostgreSQL で動くように直す

oracle.sql は、架空の受注システムで使っている、Oracle の SQL。(ここでは動かせない)
setup.sql は、移した後の PostgreSQL の表とデータ。

作るもの
  1. my.sql   7 つの SQL を、PostgreSQL の形に直したもの。はじめに setup.sql の中身を貼る
  2. 一覧     1 つずつ「すぐエラーになる」か「動くが、結果が変わる」かに分ける
              後のほうを、どうやって見つけるかも書く

動かし方
  bash ../../db-lab/run.sh my.sql

答えの例は answer.sql と answer.txt
