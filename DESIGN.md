# DESIGN

このリポジトリの構成と、その判断理由。執筆ルールは AGENTS.md に分けている。

## 目的

ロードマップの 55 項目それぞれに、eラーニングサイトから表示できるカリキュラムを用意する。執筆は人と coding agent が分担する前提で、品質は文章の注意書きではなく `scripts/check.mjs` の検査で担保する。

## 判断

| 項目 | 決めたこと | 理由 |
| --- | --- | --- |
| 静的サイト生成 | VitePress | Markdown が正本になり、コードのハイライトと全文検索が標準で付く。Vue コンポーネントで確認問題を足せる |
| URL | `/<roadmapId>/<2桁番号>` | ロードマップと 1 対 1 で、段階の並べ替えで URL が変わらない。eラーニング側に登録する ID もこれ |
| 正本 | `data/roadmap.json` | kind・level の不一致は検査でエラーにする。ロードマップを変えたら JSON を先に直す |
| 確認問題 | レッスンの frontmatter の `quiz:` | 本文と分けて機械検査できる。答えの番号の範囲外も検出する |
| 状態管理 | `status: seed → draft → review → published` | 一覧ページと検査の両方がこの値を見る。review 以上は TODO 残りを許さない |
| 受講記録 | 親サイトに postMessage で通知するだけ | 正式な記録は eラーニングサイト側が持つ。このサイトの localStorage は単体で開いたときの表示用 |
| レッスン構成 | ゴール / 全体像 / 解説 / コード例 / 手を動かす / よくある間違い / 現場では / 確認問題 | 本文の前に図で仕組みの絵を渡し、読むだけで終わらせずにサンプルを書き換えて確かめさせる。試作(test/02、java-basic/05)で決めた |
| サンプル | 本文のコードは `samples/<roadmapId>/` に置き、`<<<` で取り込む。CI で `scripts/test-samples.sh` が全サンプルを動かす | 本文のコードが動くことを、人の注意ではなく CI で保証する。試作では、手順を実際に試したことで本文の誤り(Mockito の失敗の仕方)が見つかった |
| サムネイル | Academy に登録する 1200×630 の画像を `scripts/thumbnails.mjs` で `roadmap.json` から作り、`docs/public/thumbnails/` にコミットする。深緑の枠に方眼の生成り地、文字は黒、タイトルに緑のマーカー | 55 本を同じ体裁でそろえ、タイトルを変えても作り直すだけで済む。段階・レベル・種別を載せ、一覧で見分けられるようにする。CI ではブラウザとフォントの差で見た目が変わるため作らない |
| 図 | HTML / SVG で作る Vue 部品。外枠は共通の `<Figure>`、図の本体はカリキュラムごとの `figures/` に置く | 時間軸や切り替えのある図など、仕組みを見せる図を自由に作れる。サイトのダークモードに追従し、追加の依存もない。Mermaid は配置を調整できないため使わない |
| 前章 | `docs/roadmap.md`。段階ごとに任せられる仕事、仕事の例、55 本のつながりを図で見せる。本数、時間、前提は `data/roadmap.json` と各 index.md から作る | 学ぶ理由と行き先を先に渡す。数を手で書かないので、カリキュラムを変えてもずれない |
| 前提の順番 | `prerequisites` は、同じ段階か前の段階だけを指す。必須は、必須だけを前提にする。循環させない。`scripts/check.mjs` で検査する | 前章で約束している順番を守る |
| 公開先 | GitHub Pages(`https://solxyz-jsn.github.io/ac-basicse-curriculum/`)。特定のホスティングに依存しない静的ファイルとしてビルドし、`BASE` で置き場所を変えられるようにしておく | SOLXYZ Academy は `solxyz-jsn.github.io` 配下の教材を iframe で表示できるため、Academy を変更せずに埋め込める。閲覧制限はかからない(「公開と閲覧制限」) |

## 埋め込み(iframe)の仕様

### 埋め込みモード

iframe 内で開かれると `<html class="embedded">` が付き、VitePress のヘッダ・サイドバー・目次・フッターを隠して本文だけを表示する。`?embed=1` で強制的に有効、`?embed=0` で無効にできる。

埋め込みモードでは、iframe の中でほかのページへ移動させない。Academy はページ 1 枚を 1 コンテンツとして登録し、表示中のコンテンツに学習時間や理解度を記録する。iframe の中だけが別のページへ移ると、受講者が読んでいるページと Academy の記録がずれる。また Academy の iframe は `sandbox="allow-scripts allow-same-origin"` で、新しいタブも親の画面の移動も許していない。

| リンク | 埋め込みモードでの動き |
| --- | --- |
| 同じページの見出し(`#...`) | そのまま移動する |
| サイト内のほかのページ | 押しても移動しない。リンクに見せず、本文と同じ見た目にする。前へ・次へ(ページャー)は隠す |
| 外部のサイト | 移動しない。URL をコピーして新しいタブで開くよう案内を出す |

本文のリンクを書き換える必要はない。単体で開いたときは、これまでどおりリンクとして動く。

### 子 → 親(このサイトが送るメッセージ)

すべて `postMessage(data, PARENT_ORIGIN)` で送る。`PARENT_ORIGIN` はビルド時の環境変数 `VITE_PARENT_ORIGIN`(未指定なら `*`)。

```json
{ "source": "sier-curriculum", "version": 1, "type": "...", "curriculum": "java-basic", "lesson": "06", "path": "/repo/java-basic/06" }
```

| type | 送るタイミング | 追加フィールド |
| --- | --- | --- |
| `ready` | ページ表示時とページ遷移時 | なし |
| `resize` | 本文の高さが変わったとき | `height`(px) |
| `progress` | 確認問題をすべて解いたとき | `kind: "quiz"`, `score`(0〜1), `correct`, `total` |
| `complete` | 確認問題に全問正解したとき、または完了ボタンを押したとき | `minutes` |

### 親 → 子(このサイトが受け取るメッセージ)

```json
{ "target": "sier-curriculum", "type": "theme", "value": "dark" }
```

`PARENT_ORIGIN` を指定している場合、それ以外のオリジンからのメッセージは無視する。

### 親サイト側の実装例

```js
const ORIGIN = 'https://solxyz-jsn.github.io'
window.addEventListener('message', e => {
  if (e.origin !== ORIGIN || e.data?.source !== 'sier-curriculum') return
  if (e.data.type === 'resize') iframe.style.height = e.data.height + 'px'
  if (e.data.type === 'complete') recordCompletion(e.data.curriculum, e.data.lesson)
})
```

## 公開と閲覧制限

eラーニングサイトは SOLXYZ Academy(`https://academy.solxyz.co.jp`)。Academy は `https://solxyz-jsn.github.io/` 配下の教材を iframe で表示できるため、このリポジトリを solxyz-jsn の下に置き、GitHub Pages で `https://solxyz-jsn.github.io/ac-basicse-curriculum/` に公開する。Academy 側の改修は要らない。

- CI(`.github/workflows/check.yml`)は main への push で、検査・ビルド・サンプル実行が通ったあとに GitHub Pages へデプロイする。リポジトリの Settings > Pages で Source を「GitHub Actions」にしておく
- ビルド時の `BASE` は `/<リポジトリ名>/`、`VITE_PARENT_ORIGIN` は `https://academy.solxyz.co.jp`。リポジトリの変数 `SITE_BASE`・`PARENT_ORIGIN` で上書きできる
- Academy の管理画面には、コンテンツの URL として `https://solxyz-jsn.github.io/ac-basicse-curriculum/<roadmapId>/<2桁番号>` を登録する
- 拡張子なしの URL(`/test/01`)は、GitHub Pages がそのまま `/test/01.html` を返すため、`cleanUrls: true` が動く

GitHub Pages は URL を知っていれば誰でも閲覧できる。閲覧制限はかからないため、AGENTS.md の「書かない」を守り、誰でも読める前提で書く。

閲覧制限が必要になったときは、ビルド成果物(`docs/.vitepress/dist`)を eラーニングサイトと同じドメインの下に置き、閲覧できる人を eラーニングのログインで絞る。どちらの置き方でも、ビルドは `BASE` で置き場所のパスを変えるだけで、教材のコードは変わらない。

| 置き方 | 例 | 閲覧制限 | 注意点 |
| --- | --- | --- | --- |
| サブドメイン(推奨) | `curriculum.learning.example.co.jp`(S3 + CloudFront) | eラーニングがログイン後に CloudFront の署名付き Cookie を、親ドメイン宛てに発行する | eラーニング側に Cookie 発行の改修が必要。同じサイト(登録ドメインが同じ)なので、iframe 内でも Cookie が送られる |
| eラーニングのホスティングの下 | `learning.example.co.jp/curriculum/` | eラーニングのログインがそのまま効く | eラーニングと同じオリジンになるため、教材の JavaScript から eラーニングのページやセッションに触れられる。教材に入った不具合や悪意のあるコードが、eラーニング側の脆弱性になる |

どちらの置き方でも、配信側で拡張子なしの URL(`/test/01`)を `/test/01.html` に読み替える設定が要る。S3 + CloudFront では CloudFront Functions などで読み替えないと 404 になる。

サブドメインを推奨するのは、同じオリジンにしないことで、教材側の不具合が eラーニングに及ばないようにするため。

## 未決事項

- 閲覧制限を設けるか。設ける場合の置き方は「公開と閲覧制限」の表から選ぶ
- 閲覧制限ができたあとに、AGENTS.md の「書かない」をどこまで緩めるか。閲覧制限があっても、顧客名・案件名・実案件のコードは書かない
- 完了の判定を「確認問題の全問正解」にするか、閾値(例: 80%)にするか。現状は全問正解
