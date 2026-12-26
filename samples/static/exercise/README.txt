総合演習  規約の文書を、機械の決まりにする

kiyaku.txt は、架空の受注システムのコーディング規約。
守られているかは、これまでレビューで人が見ていた。

作るもの
  1. 規約を「機械」「書式」「人」に分けた表(../04/rules.csv の形)
  2. checkstyle.xml    機械に任せるもののうち、Checkstyle で見られるもの
  3. 導入の計画        古いコードに 1,200 件の指摘があるとして、最初の 1 週間と、その後 3 か月

確かめ方
  bash check.sh           checkstyle.xml が、Bad.java の印を付けた行を全部見つけ、Good.java では黙っているか
  bash check.sh answer    答えの例を試す
