---
roadmapId: report
title: "帳票と Excel 出力"
stage: server
kind: opt
level: 2
status: review
hours: 6
owner: "教育推進チーム"
prerequisites: [java-basic, build, batch]
---

# 帳票と Excel 出力

## このカリキュラムの位置づけ

日本の業務システム特有の要件です。印字位置のミリ単位の調整に時間を取られやすいです。

請求書、納品書、給与の明細。紙や PDF で渡すものは、今も多く残っています。画面なら少しずれても使えますが、封筒の窓から宛先が見えない請求書は、全部刷り直しです。しかも、会社名の長さ、明細の件数、珍しい漢字で、試験では見えなかった崩れが本番で出ます。ここでは、**崩れる原因を先に知って、試験に入れておく**ことを目標にします。

## 到達目標

帳票設計書から帳票を作り、レイアウト崩れの原因を特定できる。

- 様式とデータを分け、ページの切れ目の決まりを設計書に書ける
- ミリで指定された位置に文字を置き、はみ出しと出せない文字を扱える
- Excel の取り込みで、見た目と中身の違いによる誤りを防げる
- 件数が増えてもメモリーが足りなくならない作りを選べる

## 前提知識

- [Java 基礎](../java-basic/)
- [Maven / Gradle](../build/)
- [バッチ処理](../batch/)

サンプルは Apache PDFBox 3.0.8 と Apache POI 5.4.1 で確かめました(2026年12月時点)。はじめの 1 回だけ、Maven がこれらを取得します(約 20 MB)。文字は、サンプルに入れてある BIZ UDゴシック(SIL Open Font License)を使います。

## レッスン

1. [帳票ツール(SVF、JasperReports など)](./01)
2. [PDF 生成](./02)
3. [Apache POI による Excel 入出力](./03)
4. [大量帳票の性能](./04)

## 総合演習

設計書と合わない納品書のプログラムを、設計書どおりに直します。

- **入力:** `samples/report/exercise`(`README.txt` に設計書と 5 つの声、`DeliveryNote.java`、`check.sh`)
- **成果物:** 直した `DeliveryNote.java` と、5 つの声の原因を書いた `cause.txt`
- **採点観点:** `check.sh` が全部 ○ になったか/原因を「ずれていた」ではなく、どの考え違いかで書いたか/0 件、ちょうど 20 件、21 件を自分でも試したか/出せない文字を黙って消さず、知らせているか/できた PDF を目でも見たか

答えの例は `samples/report/exercise/answer` にあります。

## 参考教材

- 各帳票ツールの製品マニュアル
- Apache POI 公式
  - [Apache POI(英語)](https://poi.apache.org/)
- [Apache PDFBox(英語)](https://pdfbox.apache.org/)
