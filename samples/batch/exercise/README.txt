総合演習  入金取込バッチ

銀行から届く入金の CSV を DB に入れるバッチを作り、運用の人に渡せる手順書を書く。

入力
  payments-1208.csv   入金番号,得意先,金額。6 件
  schema.sql          payments の表(check.sh が作る)

作るもの
  1. ジョブ payments を、src/main/java/com/example/batch/PaymentJob.java に書く
     ・引数は date と file。2 件ごとに確定する
     ・得意先が balances にない行は飛ばし、ログに出す。終了コードは 4
     ・引数を変えて 2 回動かしても、結果が変わらない
  2. 手順書を 1 枚書く。05/runbook.txt の形に合わせる
     ・終了コード 4 のとき、だれが、いつ、何をするか
     ・判断の期限と、連絡先の役割

確かめ方
  mvn clean package の後、bash exercise/check.sh を動かし、check.out と比べる
  (はじめは「ジョブがない」になる)

答えの例
  answer/PaymentJob.java、answer/runbook.txt
