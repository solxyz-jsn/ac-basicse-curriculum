# AGENTS

カリキュラムを執筆する人と coding agent 向けのルール。ここに書いたルールのうち機械で確かめられるものは `npm run check` が検査する。作業の最後に必ず実行し、エラーが 0 件になってから PR を出す。

## 作業の流れ

1. 担当するカリキュラムの `docs/<roadmapId>/index.md` を `status: draft` にし、`owner` を書く
2. 到達目標を「〜できる」で終わる観察可能な行動 2〜4 個に分解する
3. レッスンを 1 本ずつ書く。コードは先に `samples/<roadmapId>/` に置いて動かし、本文はそれを取り込む。図は `docs/<roadmapId>/figures/` に作る。書き終えたら `status: review` にする
4. すべてのレッスンが review になったら index.md も review にして PR を出す
5. レビューで承認されたら、レビュアーが published にする

見本は `docs/test/02.md`(流れの図)と `docs/java-basic/05.md`(時間軸の図)。構成・図・書きぶりはこれに合わせる。

## 書いてよいこと・いけないこと

- **書かない:** 顧客名、案件名、社内システムの URL や構成、実案件のコード。閲覧制限ができるまでは、誰でも読める前提で扱う(DESIGN.md「公開と閲覧制限」)
- **例に使う名前:** ドメインとメールアドレスは `example.com`、`example.net`、`example.org`、または末尾が `.example` のものだけを使う(説明用に予約されている)。`bank-example.net` のように前に文字を足した名前は、だれでも取得できるので使わない。電話番号は `03-0000-0001` の形にする。会社名と人名は架空のものにする(全ページの下に、架空だと書いてある)
- **書かない:** 確かめていない数値やバージョン。バージョンは書いた時点の情報として「2026年12月時点」のように時点を添える
- **書く:** SIer の現場で実際に起きる失敗と、その防ぎ方。一般論だけのレッスンにしない

## 文体

受講者が読むページは、です・ます体でそろえる。

- **です・ます体にするもの:** 地の文、「手を動かす」の手順、箇条書き、`<Compare>` の `#why`、確認問題の `q` と `explain`
- **短い常体や体言止めでよいもの:** 表のセル、図の `caption`、確認問題の `choices`、見出し、名詞だけの箇条書き
- **「〜できる」で終えるもの:** 「このレッスンのゴール」と「到達目標」の箇条書き(行動を並べる一覧なので、です・ます体にしない)
- 人の発言や画面の文言、設計書の例のように「」で引いたものは、引いたとおりに書く

書いた文章は、`.claude/skills/natural-japanese/` のスキル([coji/natural-japanese](https://github.com/coji/natural-japanese)、MIT)で点検する。coding agent はこのスキルを使って推敲する。lint は次のコマンドで動く(`uv` が必要)。

```bash
uv run .claude/skills/natural-japanese/scripts/lint.py --genre tech docs/java-basic/01.md
```

lint の指摘は疑いで、全部を直せという意味ではない。翻訳調・禁止語・冗長な言い回し・「〜ではなく」の多用は直す。文の長さのそろいすぎ(`low_burstiness` など)は、それだけを理由に文を変えない。直すときは、元にない事実・数値・評価を足さない。

## カリキュラム(index.md)

frontmatter:

```yaml
roadmapId: java-basic   # ディレクトリ名と同じ。変更しない
title: "Java 基礎"
stage: java
kind: must              # roadmap.json と同じ値(検査対象)
level: 1                # roadmap.json と同じ値(検査対象)
status: draft           # seed | draft | review | published
hours: 12               # 全レッスン+総合演習の目安時間(review 以上で必須)
owner: "担当者名"        # review 以上で必須
prerequisites: [git]    # 先に終えておくカリキュラムの roadmapId
```

本文の見出し(`##`)は次の 6 つをこの順で置く: このカリキュラムの位置づけ / 到達目標 / 前提知識 / レッスン / 総合演習 / 参考教材。レッスン一覧には `./01` 形式で全レッスンへのリンクを置く。

`prerequisites` は、同じ level か、より小さい level のものだけにする。`kind: must` のカリキュラムは、must だけを前提にする。どちらも検査する。`docs/roadmap.md`(前章)が、受講者にこの順番を約束している。

## レッスン(01.md, 02.md ...)

frontmatter:

```yaml
title: "レッスン名"
curriculum: java-basic  # ディレクトリ名と同じ
order: 6                # ファイル名の番号と同じ
status: review
minutes: 40             # review 以上で必須
quiz:                   # review 以上で 3 問以上
  - q: "問題文"
    choices: ["選択肢1", "選択肢2", "選択肢3"]
    answer: 1           # 0 始まりの番号
    explain: "解説"     # review 以上で必須
```

本文の見出し(`##`)は次の 8 つをこの順で置く。

| 見出し | 置くもの |
| --- | --- |
| このレッスンのゴール | 「〜できる」で終わる 1〜3 行 |
| 全体像 | 仕組みを 1 枚で見せる `<Figure>` の図と、その前後に 2〜3 文。本文を読む前に、何が起きているかの絵を渡す |
| 解説 | 図で見せた仕組みの説明。表は 2 つまで。分かりにくいところには図を足す |
| コード例 | `samples/` のコードを `<<<` で取り込む |
| 手を動かす | `<Try>` の中に、サンプルを動かし、書き換えて結果が変わることを確かめる手順 |
| よくある間違い | `###` で 1 つずつ見出しを立て、`<Compare>` で悪い例と良い例を並べる。2〜3 個 |
| 現場では | SIer の案件でこの知識がどう効くか(障害事例、設計書での扱い、レビュー観点) |
| 確認問題 | `<Quiz />` だけを置く |

- 1 レッスンは 20〜60 分で読み終えて手を動かせる量にする。超えるなら `npm run new:lesson` で分割する
- 確認問題は暗記ではなく判断を問う。選択肢の番号や位置に頼る解説を書かない
- 見出しは「〜について」ではなく内容が分かる言葉にする(`###` 以下は自由)

### 図

図は HTML / SVG で作る Vue 部品にし、`docs/<roadmapId>/figures/<名前>.vue` に置く。レッスンの先頭の `<script setup>` で読み込み、共通の外枠 `<Figure>` で囲む。

```md
<script setup>
import MockSwap from './figures/MockSwap.vue'
</script>

<Figure caption="図 1 督促処理は同じまま、渡す相手だけを入れ替える">
  <MockSwap />
</Figure>
```

- **見せるのは仕組み。** 箱に用語を並べただけの図は作らない。「何が、どこで、どう変わるか」が見て分かる図にする
- **操作できる図にする。** 現実の仕組みに変えられる値(タイムゾーン、時刻、本番とテスト)があれば、ボタンやつまみで変えられるようにする。操作は 1 つの図に 1 種類。操作しなくても、初期状態で要点が分かるようにする
- **書式をそろえる。** SVG には `class="fx"` を付け、`docs/.vitepress/theme/style.css` の「図の書式」のクラスを使う。色は意味で使う: 緑(`good`)= 正しい・テスト、赤(`bad`)= 誤り・本番の危険、青(`accent`)= 注目点、灰 = 構造。色を直接書かない(ダークモードで崩れる)
- **大きさ。** `viewBox` の幅は 680。文字は 12px 以上。線に重なる文字には `halo` を付ける
- **読み上げ。** SVG に `role="img"` と `aria-label`、ボタンに `role="radio"` / `aria-checked` などを付ける。動きは `prefers-reduced-motion` で止める
- **図の中の値も確かめる。** 図に出す日付や出力は、Java で実際に計算した値にする
- **再読み込みしてからも確かめる。** ボタンを押したときの図は、サイト内を移動して開いたときと、ページを直接開いたときの両方で見る。直接開いたときだけ中身が消える不具合があった(`config.mts` の `keepStaticInFigures` で防いでいる)
- `caption` は「図 n 何を見せる図か」を 1 文で書く

### コード例と手を動かす

本文に載せるコードは `samples/<roadmapId>/` に置き、`<<< ../../samples/<roadmapId>/...` で取り込む。本文にコピーしない。`scripts/test-samples.sh` が CI でサンプルをすべて動かすので、本文のコードは常に動くことになる。

- Maven のプロジェクト(`samples/<roadmapId>/pom.xml`): `mvn clean verify` が通ること
- Gradle のプロジェクト(`gradlew` があるフォルダ): `./gradlew clean build` が通ること。版は Wrapper で固定する
- 手順そのものを確かめるサンプル(`samples/build/04` のようにサーバーを立てるもの): 同じフォルダに `test.sh` を置く。失敗したら 0 以外で終わるようにする
- Git の操作(`samples/git/<レッスン番号>/`): 練習用リポジトリを作る `start.sh` と、コマンドを動かす `<名前>.sh`、その出力の `<名前>.out` を置く。`samples/git/lib.sh` の `run` でコマンドを動かすと、名前・日時・コミット ID が毎回同じになる。`samples/git/test.sh` が全ファイルを動かして `.out` と比べる
- ネットワーク(`samples/net/<レッスン番号>/`): 4 台のコンテナの練習環境(`compose.yaml`)で動かすコマンドを `<名前>.sh` に、その出力を `<名前>.out` に置く。`samples/net/lib.sh` の `pc` / `web` でコマンドを動かし、`break_lab 番号` で壊す。`samples/net/test.sh` が環境を起動し、全ファイルを `.out` と比べて片付ける。所要時間や MAC アドレスなど、毎回変わる値は出力に含めない
- Linux(`samples/linux/<レッスン番号>/`): 練習用サーバー(AlmaLinux のコンテナ)に SSH で入って動かすコマンドを `<名前>.sh` に、その出力を `<名前>.out` に置く。`samples/linux/lib.sh` の `ap` でコマンドを動かし、`break_lab 番号` で壊す。PID や使用量など毎回変わる値が出るものには `# 毎回変わる` と書く。`samples/linux/test.sh` は、それ以外を `.out` と比べる
- 画面(`samples/html-css/<レッスン番号>/`): HTML と、Chrome で動かして結果を出す `check.mjs`、その出力の `check.out` を置く。`samples/html-css/browser.mjs` の `withPage` で、画面の幅の変更、Tab や Enter、クリック、送られた値の確認ができる。`samples/html-css/test.sh` が `.out` と比べる。文字の幅で変わる数値は、OS によって違うので出力に含めない
  - サーバーの返事が要る画面は、`samples/js/server.mjs` を `start(0)` で起動して開く。コンソールの内容とエラーは `logs()` で読める
- サーバーを起動するアプリ(`samples/servlet/<レッスン番号>/`): 1 ファイルの `App.java` と、`curl` を打つ `<名前>.sh`、その出力の `<名前>.out` を置く。`samples/servlet/lib.sh` の `start_app` で起動し、`run` でコマンドを、`log` でアプリの側の出力を出す。セッション ID は `test.sh` が `ID-1` の形にそろえる。`UPDATE=1 bash test.sh` で `.out` を書き直せる
- Spring Boot のアプリ(`samples/spring-core/`、`samples/thymeleaf/`、`samples/rest/`): レッスン番号のフォルダを Maven のモジュールにし、親の `pom.xml` に並べる。起動して確かめる `<名前>.sh` と、その出力の `<名前>.out` を置く。`samples/spring-core/lib.sh` の `start_app` で起動し、`call` で `curl -i` を打ち、`log` でアプリの側の出力を出す。URL に日本語を入れるときは `call -G --data-urlencode` を使う。総合演習は、受講者と `answer/` が同じテストを使い、`test.sh` が「はじめはテストが通らない」ことも確かめる
- DB を 1 人または 2 人で操作する手順(`samples/db-design/`、`samples/tx/`): 1 人なら `<名前>.sql`、2 人が同時に操作するなら `<名前>.steps`(`A:` `B:` で始まる行を、上から順に動かす)を置き、出力を `<名前>.out` に置く。`samples/db-lab/run.sh` が、毎回まっさらな PostgreSQL のコンテナで動かす。Java から DB を使うサンプル(`samples/spring-data/`)は、`run.sh up` で同じ DB を動かす。DB が要るので、Maven のテストではなく `test.sh` で確かめる
- Spring Security(`samples/spring-sec/`): `lib.sh` の `web` が、クッキーを覚えたまま `curl` を打つ。セッション ID やトークンは、`test.sh` が `ID-1`、`TOKEN-1` の形にそろえる
- DB とアプリを両方使うサンプル(`samples/batch/`、`samples/sec/`): `lib.sh` が DB の用意とアプリの起動をし、`<名前>.sh` の出力を `<名前>.out` と比べる
- Web サーバーと AP サーバー(`samples/ap-server/`): `lib.sh` の `start_ap 番号` で `App.java` を、`start_web nginx 設定ファイル` で nginx か Apache のコンテナを起動し、`get` で応答を、`weblog` で Web サーバーの失敗の記録を出す。Tomcat は `02/tomcat.sh` が決まった版を取得し、ハッシュ値を確かめて `02/work/` に置く
- CI の設定(`samples/cicd/`): 本物の GitHub Actions では動かさない。`run.mjs` が `run:` の行を手元で順に動かす。本文では「まねる」と書く
- AWS(`samples/aws/`): **アカウントにはつながない。** 決まりをまねるプログラムと、CloudFormation のテンプレートを置く。テンプレートは `cfn-lint` と `review.mjs` で調べるだけで、作ったとは書かない。料金の数値は書かない
- IaC(`samples/iac/`): AWS にはつながず、ファイルを作るプロバイダーで動かす。`lib.sh` が Terraform をコンテナで動かし、プロバイダーは公式の配布元から決まった版を取得してハッシュ値を確かめる。`<名前>.sh` の出力を、行の順番を並べ替えてから `.out` と比べる
- 監視(`samples/monitor/`): トレースの時間と番号は、毎回変わるので標準エラー出力に分ける
- 性能試験(`samples/perf-test/`): `01/run.sh` が JMeter を取得してハッシュ値を確かめ、同じフォルダの `App.java` だけに負荷をかける。時間の値は標準エラー出力に分け、目標に対する○×と回数だけを `.out` と比べる
- はじめは不合格になる演習の点検は `check.sh` にする。`test.sh` という名前のものは、CI がすべて動かし、失敗とみなす
- キャッシュと全文検索(`samples/nosql/`): `lib.sh` が Redis と OpenSearch のコンテナを用意し、毎回空にする。`<名前>.sh` の出力を `.out` と比べる。消えた件数のように毎回変わる値は、標準エラー出力に分ける
- メッセージング(`samples/async/`): `lib.sh` が Kafka と RabbitMQ のコンテナを用意する。Amazon SQS は動かさず、動かしていないと書く
- 静的解析(`samples/static/`)と依存関係(`samples/deps/`): 道具の出力は、毎回同じになる部分だけを `.out` に残す。脆弱性の情報は、調べた時点のものを JSON で置き、テストのたびに外へ聞きに行かない
- Docker(`samples/docker/`): `test.sh` が箱を作り、動かし、片付ける。起動や停止の時間は出力に含めない。ECS と Kubernetes は動かさず、決まりをまねる `Main.java` で確かめる
- OpenAPI(`samples/openapi/`)、TypeScript(`samples/ts/`)、SPA(`samples/spa/`): `npm ci` で入る部品を使う。画面は `check.mjs` が Chrome で操作して確かめる。YAML の項目名に `no` や `yes` を使わない(真偽の値と読まれることがある)
- サポートの終わった製品(`samples/legacy/`): 取得も実行もしない。動きをまねた `Main.java` を置き、本文で「まねた」と断る
- 帳票(`samples/report/`): `lib.sh` の `run` でクラスを動かす。できた PDF は、位置を取り出して調べ、画像にして目でも見る。文字は `fonts/` のもの(使用条件の `OFL.txt` も一緒に置く)を使う
- AI の出力(`samples/ai-assist/`、`samples/ai-docs/`): AI は呼び出さない。「AI が作りそうなもの」として教材用に書いた例だと、本文で必ず断る
- エージェント運用(`samples/ai-harness/`): AI は呼び出さない。AI の変更の代わりに `02/changes/` の例を、AI の代わりに決まった順で道具を呼ぶ `03/host.mjs` を使う。MCP の部品は `03/package.json` にだけ入れる(`npm ci` は `test.sh` が動かす)
- ほかのサーバーへ送る手順(`samples/integration/02/`): `samples/linux` の練習用サーバーを受け取る側として使う
- 手元で動かせない製品(Oracle、MySQL、SQL Server など): 動かしたとは書かない。公式の説明書へのリンクを付け、似た動きを別の製品で作ったものには「まねる」と書く
- 移行(`samples/migration/`): `run.sh` が `01/setup.sql` の移行元のデータを作り直してから SQL を動かす。DB は `samples/db-lab` のものを使う
- 設計書の例(`samples/basic-design/`、`samples/req/`): 設計書は `.txt`、点検できる表は `.csv` にし、表を点検する `Main.java` を同じフォルダに置く
- 並行処理(`samples/concurrency/`): 不具合を起こすサンプルは、`CountDownLatch` や待ちで処理が必ず重なるようにし、毎回同じ結果にする。毎回変わる件数や時間は、標準エラー出力に分ける
- JVM(`samples/jvm/`): わざと落とす、固まらせるプログラムは `Main.java` にせず、`test.sh` が終了コードやダンプを確かめる。落とすものには `-Xmx` と `-XX:+ExitOnOutOfMemoryError` を付ける(付けないと、落ちずに固まることがある)
- SQL の性能(`samples/db-perf/`): `run.sh` が `setup.sql` のデータを毎回作り直して `.sql` を動かす。比べるのは、時間ではなく読んだブロックの数。`UPDATE=1 bash test.sh` で `.out` を書き直せる
- 1 ファイルのプログラム(`samples/<roadmapId>/<レッスン番号>/Main.java`): `java Main.java` の出力を同じフォルダの `expected.txt` に置く
- SQL(`samples/sql/lessons/<レッスン番号>/*.sql`): psql の出力を同じ名前の `.out` に置く。本文では `<<< ....out{txt}` で結果も取り込む。`samples/sql` の Maven のテストが、PostgreSQL のコンテナで全ファイルを実行して `.out` と比べる。データを変える SQL は `ROLLBACK` で終える
- サンプルは JDK 25 で動かす(CI も同じ)。書き方は Java 21 の案件でも使えるものにし、`pom.xml` の版は 21 のままにする。版で結果が変わるものは、両方の版で動かして違いを書く。出力をコメントに書くときは、実際に動かした結果を写す
- 版の衝突や脆弱性を見せるために、わざと古い版に固定する依存は、`.github/dependabot.yml` の `ignore` にディレクトリごと足す。足さないと Dependabot が版を上げる PR を出し、本文や `.out` と合わなくなる
- 「手を動かす」の手順は `<Try :minutes="15" dir="samples/<roadmapId>">` の中に番号付きで書く。「書き換えるとこう失敗する」と書く手順は、必ず実際に書き換えて動かし、出たメッセージを写す
- 「よくある間違い」の悪い例・良い例は短い断片でよいので、`<Compare>` の `#bad` / `#good` に直接書く。理由は `#why` に書く

### 動かす環境

受講者の環境は `docs/setup.md` にまとめる。Windows では WSL の Ubuntu の中で全部を動かす前提で書き、Git Bash や PowerShell の手順は書かない。

- ページの上に出る「使う道具」は、`samples/<roadmapId>/` のファイルから自動で決まる(`docs/.vitepress/theme/curricula.data.ts`)
- 新しい道具を使うときは、`docs/setup.md` と、点検用の `samples/check-env.sh` に足す
- 日本語を出力する `.sh` は、`LC_ALL` を直接決めず、`samples/utf8.sh` を読み込む。WSL の Ubuntu には、はじめは `en_US.UTF-8` がない
- 改行は `.gitattributes` で変換しないようにしてある。シェルスクリプトは LF で保存する

## 検査ルール(scripts/check.mjs)

| 対象 | 常に | review / published のとき |
| --- | --- | --- |
| index.md | roadmapId・kind・level が roadmap.json と一致、必須見出し、全レッスンへのリンク、prerequisites の存在 | TODO なし、hours・owner あり、全レッスンが同じ status 以上 |
| レッスン | curriculum・order・title、必須見出し 8 つ、`<Quiz />`、quiz の answer が範囲内、`<<<` で取り込むファイルの存在 | TODO なし、minutes あり、確認問題 3 問以上、全問に explain、「全体像」に `<Figure>`、「手を動かす」に `<Try>`、「よくある間違い」に `<Compare>`、Java 段階はコード例に Java のコード |
| samples/ | — | CI で `scripts/test-samples.sh` を実行し、テストの失敗や `expected.txt` との差分があれば失敗させる |

TODO は HTML コメント(`<!-- -->`)の中なら残してよい。
