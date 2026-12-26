#!/usr/bin/env bash
# 書式をそろえたコミットを、履歴の調べものから外す
cd "$(dirname "$0")"; D=$PWD
export LC_ALL=${LC_ALL:-en_US.UTF-8} GIT_CONFIG_GLOBAL=/dev/null GIT_CONFIG_NOSYSTEM=1
T=$(mktemp -d); trap 'rm -rf "$T"' EXIT; cd "$T"
commit() { # 名前 日付 説明
  git add -A
  GIT_AUTHOR_NAME=$1 GIT_AUTHOR_EMAIL=$1@example.com GIT_COMMITTER_NAME=$1 GIT_COMMITTER_EMAIL=$1@example.com \
    GIT_AUTHOR_DATE="$2T10:00:00+0900" GIT_COMMITTER_DATE="$2T10:00:00+0900" git commit -qm "$3"
}
git init -q -b main
cp "$D/Before.java" Fee.java; commit sato 2024-04-10 "送料の計算を作る"
java -jar "$D/work/google-java-format-2.0.0-all-deps.jar" -r Fee.java; commit tanaka 2026-12-01 "書式だけをそろえる"
git rev-parse HEAD > .git-blame-ignore-revs
line=$(grep -n 'fee = amount' Fee.java | cut -d: -f1)
who() { git blame -L "$line,$line" --line-porcelain "$@" Fee.java | sed -n 's/^author //p; s/^summary /  /p'; }
echo '$ git blame Fee.java'; who
echo '$ git blame --ignore-revs-file .git-blame-ignore-revs Fee.java'; who --ignore-revs-file .git-blame-ignore-revs
