#!/usr/bin/env bash
cd "$(dirname "$0")"
export LC_ALL=${LC_ALL:-en_US.UTF-8}
. ../get-lib.sh
T=$(mktemp -d); trap 'rm -rf "$T"; docker rmi -f docker-lab:one docker-lab:two docker-lab:next > /dev/null 2>&1' EXIT
cp -R ../app "$T/app"; cd "$T/app"
echo "DB_PASSWORD=himitsu" > .env          # 手元だけのファイル。箱に入ってはいけない
build() { docker build -q -t "docker-lab:$1" -f "$2" "$3" > /dev/null || exit 1; }
yes() { [ "$1" = 0 ] && echo はい || echo いいえ; }
look() {
  echo "  コンパイラー(javac)が入っている: $(docker run --rm "$1" sh -c 'command -v javac' > /dev/null; yes $?)"
  echo "  ソース(App.java)が入っている: $(docker run --rm "$1" test -f App.java; yes $?)"
  echo "  手元の .env が入っている: $(docker run --rm "$1" test -f .env; yes $?)"
  echo "  動かす利用者: $(docker run --rm "$1" id -un)"
}
echo "# 1 段で作った箱(Dockerfile.one、.dockerignore なし)"
mkdir "$T/one"; cp -R . "$T/one/"; rm "$T/one/.dockerignore"; cp "$OLDPWD/Dockerfile.one" "$T/one/"
build one "$T/one/Dockerfile.one" "$T/one"; look docker-lab:one
echo "# 2 段で作った箱(Dockerfile)"
build two Dockerfile .; look docker-lab:two
size() { docker image inspect -f '{{.Size}}' "$1"; }
[ "$(size docker-lab:two)" -lt "$(size docker-lab:one)" ] && echo "大きさ: 2 段のほうが小さい"
[ -n "$SHOW" ] && echo "  1 段 $(($(size docker-lab:one) / 1000000)) MB、2 段 $(($(size docker-lab:two) / 1000000)) MB"

echo
echo "# ソースを 1 行だけ直して、作り直す"
sed -i.bak "s/\"起動した\"/\"起動した $RANDOM$RANDOM\"/" App.java; rm App.java.bak
docker build --progress=plain -t docker-lab:next . > "$T/log" 2>&1 || exit 1
grep '^COPY\|^RUN' Dockerfile | while read -r step; do
  no=$(grep -F "] $step" "$T/log" | head -1 | cut -d' ' -f1)      # その手順の番号
  if grep -q "^$no CACHED" "$T/log"; then echo "  前のものを使う: $step"; else echo "  作り直す:       $step"; fi
done
exit 0
