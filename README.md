# SIer Java カリキュラム

SIer Javaフルスタック ロードマップの各項目(55 カリキュラム)の学習コンテンツを、静的サイトとしてビルドするリポジトリです。社内 eラーニングサイトから iframe で埋め込んで表示します。

## はじめかた

```bash
npm install
npm run dev        # http://localhost:5173 でプレビュー
npm run check      # カリキュラムの機械検査
npm run build      # docs/.vitepress/dist に静的サイトを出力
bash scripts/test-samples.sh   # samples/ のコードをすべて動かす(JDK 25、Maven、Docker が必要)
```

埋め込み表示の確認は `npm run dev` のあと `http://localhost:5173/embed-test.html` を開きます。iframe 内で開いたときの見た目と、親サイトに届く postMessage を確認できます。

## 構成

```
data/roadmap.json        ロードマップ(カリキュラムの一覧と、種の元データ)。正本
docs/<roadmapId>/        カリキュラム 1 つ = ディレクトリ 1 つ
  index.md               概要(位置づけ・到達目標・前提・レッスン一覧・総合演習・教材)
  01.md, 02.md ...       レッスン
  figures/               レッスンの図(Vue 部品)
samples/<roadmapId>/     レッスンが取り込む、動くサンプルコード
docs/.vitepress/         サイト設定とテーマ(埋め込みモード、確認問題、完了通知、図・比較・やってみるの部品)
docs/public/thumbnails/  Academy に登録するサムネイル(1200×630)。scripts/thumbnails.mjs で作る
scripts/seed.mjs         roadmap.json から種を生成(既存ファイルは上書きしない)
scripts/new-lesson.mjs   レッスンを 1 つ追加
scripts/thumbnails.mjs   サムネイルを生成(Chrome / Edge のヘッドレスモードで描画する)
scripts/check.mjs        検査。CI で実行する
scripts/test-samples.sh  samples/ の実行。CI で実行する
```

## よく使うコマンド

```bash
npm run new:lesson -- java-basic "文字列と StringBuilder"   # レッスン追加
npm run seed -- java-basic                                # 種を再生成(既存は残る)
npm run thumbnails                                        # サムネイルをすべて作り直す
npm run thumbnails -- java-basic setup                    # 指定したものだけ作り直す
```

### サムネイル

カリキュラムごとに 1 枚と、はじめに(`roadmap`)・環境の準備(`setup`)の 2 枚を `docs/public/thumbnails/<id>.png` に作ります。公開後は `<公開先>/thumbnails/<id>.png` で参照でき、Academy のコースやコンテンツの画像に登録します。タイトル・段階・レベル・種別は `data/roadmap.json` と各ページの frontmatter から取るので、ロードマップを変えたら作り直してコミットしてください。サムネイルが足りないと `npm run check` がエラーにします。

描画には手元の Chrome か Edge を使います(日本語フォントは Noto Sans JP を想定)。見つからない場合は `CHROME_PATH` に実行ファイルのパスを指定します。

## 公開

`https://solxyz-jsn.github.io/ac-basicse-curriculum/` に GitHub Pages で公開し、SOLXYZ Academy から iframe で表示します(DESIGN.md「公開と閲覧制限」)。誰でも閲覧できるため、AGENTS.md の「書かない」を守ってください。

CI(`.github/workflows/check.yml`)は検査・ビルド・サンプル実行を行い、ビルド成果物を artifact `site` として残します。main への push では、すべて通ったあとに GitHub Pages へデプロイします。リポジトリの Settings > Pages で Source を「GitHub Actions」にしておいてください。

置き場所のパスは既定で `/<リポジトリ名>/`、埋め込み先のオリジンは既定で `https://academy.solxyz.co.jp` です。それぞれリポジトリの変数 `SITE_BASE`、`PARENT_ORIGIN` で上書きできます。Academy の管理画面には、コンテンツの URL として `https://solxyz-jsn.github.io/ac-basicse-curriculum/java-basic/01` のような URL を登録します。

執筆のルールは [AGENTS.md](./AGENTS.md)、構成の判断理由と埋め込みの仕様は [DESIGN.md](./DESIGN.md) を参照してください。
