---
title: "動かす環境の準備"
---

<script setup>
import WslLayers from './.vitepress/theme/components/roadmap/WslLayers.vue'
</script>

# 動かす環境の準備

サンプルを自分の PC で動かすための準備です。**はじめに 1 回だけ**行います。ダウンロードが多いので、時間に余裕のある日に済ませてください。

各カリキュラムの最初に、使う道具が書いてあります。図と本文を読み、確認問題を解くだけなら、準備は要りません。

## Windows では、WSL の中で全部を動かす

サンプルの多くは、Linux のシェル(`bash`)と Docker を使います。Windows だけでは、どちらも動きません。そこで **WSL 2** を入れます。Windows の中で Linux を動かす、Microsoft の仕組みです。

<Figure caption="図 1 Windows のどこに何が入るか。教材も JDK も Docker も WSL の側に置き、Windows からは見るだけにする">
  <WslLayers />
</Figure>

**Docker Desktop を使う場合も、WSL 2 を入れます。** Docker Desktop には Hyper-V で動かす方式もありますが、Windows の Home では使えず、この教材のシェルスクリプトを動かす場所も別に要ります。

### 先に、会社に確かめること

| 確かめること | 理由 |
| --- | --- |
| WSL を使ってよいか、管理者の権限があるか | WSL を入れるときに要る。会社の PC では、情報システム部門の作業になることがある |
| 仮想化が有効か(タスク マネージャーの「パフォーマンス」→「CPU」→「仮想化」) | 無効だと、WSL 2 が動かない。直すには、PC の起動時の設定(BIOS / UEFI)を変える |
| プロキシや VPN を通すか | 通すときは、下の「会社のネットワークで失敗するとき」の設定が要る |
| Docker Desktop の契約があるか | 契約がなくても、下の手順 3 の A なら進められる |

Docker Desktop は、**従業員が 250 人以上、または年間の売上が 1,000 万ドル以上の会社が仕事で使うと、有償**です(2026年12月時点。正しい条件は[契約の本文](https://www.docker.com/legal/docker-subscription-service-agreement/)で確かめます)。研修も仕事のうちです。個人で無料だからと、会社の PC に入れないでください。

## Windows での手順

### 1. WSL と Ubuntu を入れる

PowerShell を**管理者として**開き、入れられる一覧に `Ubuntu-26.04` があることを確かめてから、入れます。

```powershell
wsl --update
wsl --list --online
wsl --install -d Ubuntu-26.04
```

終わったら PC を再起動します。スタートメニューから Ubuntu を開くと、利用者の名前とパスワードを決める画面になります。Windows のものとは別です。パスワードは、打っても画面に出ません。

次のコマンドで、`VERSION` の列が `2` であることを確かめます。

```powershell
wsl --list --verbose
```

`Ubuntu-26.04` にするのは、教材のサンプルを動かして確かめた版だからです(2026年12月時点)。

### 2. 道具を入れる

**ここから先は、全部 Ubuntu のターミナルで打ちます。** PowerShell やコマンド プロンプトではありません。

```bash
sudo apt update
sudo apt install -y git curl unzip xxd xz-utils openssh-client openjdk-25-jdk maven
```

Node.js だけは、公式の配布元から入れます。Ubuntu の標準の `nodejs` は、TypeScript をそのまま動かす機能が外されていて、`ts` のサンプルが動きません(2026年12月時点)。

```bash
cd /tmp
V=v24.24.0
curl -fLO https://nodejs.org/dist/$V/node-$V-linux-x64.tar.xz
curl -fsSL https://nodejs.org/dist/$V/SHASUMS256.txt | grep "node-$V-linux-x64.tar.xz" | sha256sum -c
```

最後の行は、取ったファイルが公式のものと同じかを調べています。`OK` と出たら、入れます。

```bash
sudo tar -xJf node-v24.24.0-linux-x64.tar.xz -C /usr/local --strip-components=1 --no-same-owner
node -v
```

`v24.24.0` と出れば入っています。CPU が Arm の PC では、`x64` を `arm64` に読み替えます。

Windows の側に JDK や Node.js が入っていても、Ubuntu の側に別に入れます。

### 3. Docker を入れる

**A と B の、どちらか一方だけ**にします。両方を入れると、どちらの Docker につながっているのか分からなくなります。

**A. WSL の Ubuntu に入れる(おすすめ)。** Docker Desktop の契約は要りません。

```bash
sudo apt install -y docker.io docker-compose-v2 docker-buildx
sudo usermod -aG docker $USER
```

2 行目は、`sudo` を付けずに `docker` を使えるようにする設定です。効かせるために、PowerShell で次を打ってから、Ubuntu を開き直します。

```powershell
wsl --shutdown
```

**B. Docker Desktop を使う(会社に契約がある場合)。** [公式の手順](https://docs.docker.com/desktop/setup/install/windows-install/)で Windows に入れます。Settings の Resources → WSL Integration で、`Ubuntu-26.04` を有効にします。

どちらでも、Ubuntu のターミナルで次を打ち、`Hello from Docker!` と出れば動いています。

```bash
docker run --rm hello-world
```

### 4. 教材を、Ubuntu の側に置く

教材のファイル(このサイトのリポジトリ)の受け取り方は、研修の担当者に聞きます。

Git で受け取る場合は、ホーム(`~`)の下に取ります。

```bash
cd ~
git clone 教材のURL curriculum
```

zip で受け取った場合は、Windows のダウンロードのフォルダーから広げます。

```bash
mkdir -p ~/curriculum
unzip "/mnt/c/Users/Windowsの利用者名/Downloads/教材.zip" -d ~/curriculum
```

**`/mnt/c/` の下(Windows の側)に置いたまま動かさないでください。** 読み書きが遅いうえに、鍵のファイルの権限を変えられず、`ssh` を使うサンプルが動きません。

### 5. 点検する

教材のフォルダーで、部品を取り込んでから、点検のスクリプトを動かします。

```bash
cd ~/curriculum
npm ci
bash samples/check-env.sh
```

全部に `○` が付き、`準備ができました` と出れば終わりです。`×` が付いたときは、その下に直し方が出ます。

### 6. エディターから開く

Windows に [VS Code](https://code.visualstudio.com/) と、拡張機能の「WSL」を入れます。Ubuntu のターミナルで次を打つと、Windows の VS Code で、Ubuntu の側のファイルが開きます。

```bash
cd ~/curriculum && code .
```

VS Code の中のターミナルも、Ubuntu になります。Java の拡張機能(Extension Pack for Java)は、この状態で入れると、Ubuntu の側に入ります。

## つまずきやすいところ

| 出たもの | 原因 | 直し方 |
| --- | --- | --- |
| `permission denied while trying to connect to the Docker daemon` | 手順 3 の設定が、まだ効いていない | PowerShell で `wsl --shutdown` を打ち、Ubuntu を開き直す |
| `Cannot connect to the Docker daemon` | Docker が動いていない | A は `sudo systemctl start docker`。B は Docker Desktop を起動し、WSL Integration を確かめる |
| `$'\r': command not found` | スクリプトの改行が、Windows の形(CRLF)になっている | 下の「改行が CRLF になっているとき」を見る |
| `port is already allocated`、`Address already in use` | 前のサンプルが、動いたまま残っている | `docker ps` で名前を見て、自分が起動したものだけを `docker stop 名前` で止める。アプリは `Ctrl + C` で止める |
| `mvn` のたびに、`sun.misc.Unsafe` の `WARNING` が 4 行出る | JDK 25 が、Maven の中の古い部品に注意している | そのままでよい。成功か失敗かは、最後の `BUILD SUCCESS` か `BUILD FAILURE` で見る |
| `Could not transfer artifact` | 部品のダウンロードが、途中で切れた | もう一度、同じコマンドを打つ。毎回同じなら、下のネットワークの項目を見る |
| PC が重い | WSL とコンテナが、メモリーを使っている | 使い終わったコンテナを止め、PowerShell で `wsl --shutdown` を打つ |

### 改行が CRLF になっているとき

点検で `× シェルスクリプトの改行が CRLF になっている` と出るのは、**Windows の Git で取ったファイル**を使っているときです。Windows の Git は、ファイルを取り出すときに、改行を Windows の形に変える設定になっていることがあります。

今の教材には、変えさせない設定(`.gitattributes`)が入っています。ただし、**設定が入る前に取ったフォルダーは、`git pull` しても直りません。** 変わっていないファイルは、書き直されないからです。

いちばん確かなのは、Ubuntu のターミナルで、別の名前のフォルダーに取り直すことです。

```bash
cd ~
git clone 教材のURL curriculum-new
bash curriculum-new/samples/check-env.sh
```

前のフォルダーに自分で書いたコードがあれば、写してから消します。zip で受け取った場合は、Windows の側で作り直した zip ではなく、元の zip を Ubuntu の中で広げます。

### 会社のネットワークで失敗するとき

`apt`、`docker`、`mvn`、`npm` は、それぞれが別々にインターネットへつなぎます。**プロキシの設定も、別々に要ります。** ブラウザーで見えるのに `apt update` だけが失敗する、ということが起きます。

- 失敗したコマンドと、出たメッセージの全文を持って、会社のネットワークの担当者に、プロキシの場所と、社内の証明書が要るかを聞きます
- Maven の設定の書き方は、[Maven / Gradle のレッスン 04](./build/04) で扱っています
- Docker がイメージを取るときの設定は、[公式の説明](https://docs.docker.com/engine/daemon/proxy/)に従います

研修で大勢が同じ回線から一斉に `mvn` を動かすと、部品の配布元(Maven Central)に回数を制限されて、`429` で失敗することがあります。時間をずらすか、社内に部品の置き場所(社内リポジトリ)があれば、そちらから取ります。

証明書のエラーを、確認を飛ばす設定で消してはいけません。理由は[ネットワークのレッスン 05](./net/05) で扱います。

## 画面の自動の採点に、Chrome を使う場合

`html-css`、`js`、`spa` の `node check.mjs` は、Ubuntu の側の Chrome を使います。画面を見るだけなら、Windows のブラウザーで足ります。必要になってから入れてください。

```bash
cd /tmp
curl -LO https://dl.google.com/linux/direct/google-chrome-stable_current_amd64.deb
sudo apt install -y ./google-chrome-stable_current_amd64.deb
```

## Mac の場合

WSL は要りません。`bash` は初めから入っています。JDK 25、Maven、Node.js 22 以上、Docker を入れ、手順 5 の点検を動かします。Docker Desktop の契約の条件は、Windows と同じです。

## どこまで確かめてあるか

手順 2 の道具と、手順 3 の A の Docker の部品は、Ubuntu 26.04 に入れて、教材のサンプルが動くことを確かめています(2026年12月時点)。確かめたのは Ubuntu のコンテナの中で、`linux` と `integration` のサンプルは、そこでは動かせていません(自動のテストでは動いています)。Chrome を入れるコマンドも、同じところで確かめました。**WSL を入れる手順、WSL の中での Docker の起動、Docker Desktop、VS Code は、公式の説明などをもとに書いたもので、Windows の実機では動かしていません。** 違うところがあれば、研修の担当者に知らせてください。

- [WSL を入れる(Microsoft)](https://learn.microsoft.com/ja-jp/windows/wsl/install)
- [Docker Desktop を Windows に入れる(Docker)](https://docs.docker.com/desktop/setup/install/windows-install/)
- [WSL で使うときのファイルの置き場所(Docker)](https://docs.docker.com/desktop/features/wsl/best-practices/)
