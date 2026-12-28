#!/usr/bin/env bash
# サンプルを動かす道具がそろっているかを調べる。docs/setup.md から使う
cd "$(dirname "$0")" || exit 1
bad=0
ok() { echo "○ $1"; }
ng() { echo "× $1"; echo "    → $2"; bad=$((bad + 1)); }

# 版を比べる: at_least 名前 今の版 必要な版 直し方
at_least() {
  if [ -z "$2" ]; then ng "$1 がない" "$4"
  elif [ "$2" -ge "$3" ]; then ok "$1 $2"
  else ng "$1 $2 は古い($3 以上が要る)" "$4"; fi
}
at_least "JDK" "$(javac -version 2>&1 | sed -n 's/^javac \([0-9]*\).*/\1/p')" 25 "sudo apt install openjdk-25-jdk"
at_least "Node.js" "$(node -v 2> /dev/null | sed 's/^v\([0-9]*\).*/\1/')" 22 "docs の「動かす環境の準備」の手順 2"
# Ubuntu の標準の nodejs は、TypeScript をそのまま動かす機能が外されている
if command -v node > /dev/null; then
  case "$(node -p 'process.features.typescript' 2> /dev/null)" in
    strip | transform) ok "Node.js で TypeScript が動く" ;;
    *) ng "この Node.js($(command -v node))では TypeScript が動かない" "docs の「動かす環境の準備」の手順 2 の、公式の Node.js を入れる" ;;
  esac
fi
for c in "mvn maven" "git git" "curl curl" "unzip unzip" "xxd xxd" "ssh openssh-client"; do
  set -- $c
  if command -v "$1" > /dev/null; then ok "$1"; else ng "$1 がない" "sudo apt install $2"; fi
done
# Maven は、別に入っている古い JDK を使うことがある
if command -v mvn > /dev/null; then
  used=$(mvn -v 2> /dev/null | sed -n 's/^Java version: \([0-9]*\).*/\1/p')
  if [ "${used:-0}" -ge 25 ]; then ok "Maven が使う JDK $used"; else ng "Maven が使う JDK が ${used:-不明}" "JAVA_HOME を JDK 25 の場所に変える"; fi
fi

if ! command -v docker > /dev/null; then ng "docker がない" "docs の「動かす環境の準備」の手順 3"
elif docker info > /dev/null 2>&1; then ok "Docker が動いている"
elif docker info 2>&1 | grep -qi 'permission denied'; then ng "Docker を使う権限がない" 'sudo usermod -aG docker $USER の後、PowerShell で wsl --shutdown を動かして開き直す'
else ng "Docker が動いていない" "sudo systemctl start docker(Docker Desktop なら、起動して WSL Integration を有効にする)"; fi
if docker compose version > /dev/null 2>&1; then ok "docker compose"; else ng "docker compose がない" "sudo apt install docker-compose-v2"; fi

case "$PWD" in
  /mnt/[a-z]/*) ng "教材が Windows の側($PWD)にある" "WSL の側(~/ の下)に置き直す。遅いうえに、鍵の権限を変えられず ssh のサンプルが動かない" ;;
  *) ok "教材の置き場所" ;;
esac
if grep -q $'\r' git/lib.sh; then ng "シェルスクリプトの改行が CRLF になっている" "docs の「動かす環境の準備」の「改行が CRLF になっているとき」"; else ok "改行(LF)"; fi

echo
if [ "$bad" = 0 ]; then echo "準備ができました"; else echo "直すところが $bad か所あります"; exit 1; fi
