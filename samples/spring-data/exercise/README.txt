総合演習  受注の検索と、出荷の登録を、MyBatis で作る

画面からの要望
  1. 受注の一覧を、得意先の名前(一部)、状態(複数)、受注日の範囲で絞り込む。どれも、入れなくてよい
  2. 一覧には、受注番号、得意先の名前、状態、明細の件数を出す。新しい受注日の順、同じ日は受注番号の大きい順
  3. 出荷の登録では、受付中(RECEIVED)の受注だけを出荷済(SHIPPED)にする。ほかの人が先に変えていたら、知らせる

用意してあるもの
  src/main/java/…/OrderSearch.java   検索の条件
  src/main/java/…/OrderRow.java      一覧の 1 行
  src/main/java/…/OrderMapper.java   作る Mapper の形
  src/main/resources/mapper/OrderMapper.xml   ここに SQL を書く
  src/test/java/…/OrderMapperTest.java        できたかを確かめるテスト(書き換えない)

進め方
  bash ../../db-lab/run.sh up
  mvn test                     はじめは失敗する。全部通るまで、XML を書く

確かめること
  - ログに出る SQL は、一覧の件数が増えても 1 回か
  - 得意先の名前に % や _ を入れたとき、どう扱うかを決めたか
  - 条件を 1 つも入れないとき、何件返るか。それでよいか
