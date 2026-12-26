# 練習用リポジトリを作るスクリプトの共通部品。
# 個人の設定を読まず、日時と名前を固定して、誰が動かしても同じ結果(同じコミット ID)にする
export GIT_CONFIG_GLOBAL=/dev/null GIT_CONFIG_NOSYSTEM=1 LC_ALL=C GIT_PAGER=cat GIT_EDITOR=true

# new_repo フォルダ : 空のリポジトリを作って中に入る
new_repo() {
  if [ -e "$1/.git" ]; then
    echo "$1 がすでにあります。フォルダを消してからやり直してください" >&2
    exit 1
  fi
  mkdir -p "$1" && cd "$1" || exit 1
  git init -q -b main .
  git config user.name 'Sato'
  git config user.email 'sato@example.com'
}

# 次のコミットの日時を決める(今あるコミットの数だけ 10 分ずつ進める)
tick() {
  local n t
  n=$(git rev-list --all --count 2>/dev/null || echo 0)
  t="$((1767225600 + n * 600)) +0900"
  export GIT_AUTHOR_DATE="$t" GIT_COMMITTER_DATE="$t"
}

# save メッセージ : すべての変更をコミットする
save() {
  tick
  git add -A
  git commit -q -m "$1"
}

# run コマンド... : コマンドを「$ コマンド」と表示してから動かす(hint の行と、上書きされる進捗表示は省く)
run() {
  local a line='$'
  for a in "$@"; do
    case "$a" in
      *[\ \{\*]* | *[!\ -~]*) line="$line \"$a\"" ;;
      *) line="$line $a" ;;
    esac
  done
  echo "$line"
  tick
  "$@" 2>&1 | perl -pe 's/.*\r//; s/\e\[K//g' | grep -v '^hint:'
  echo
}

# start フォルダ番号 : そのレッスンの練習用リポジトリを一時フォルダに作って中に入る
start() {
  WORK=$(mktemp -d)
  trap 'rm -rf "$WORK"' EXIT
  bash "$1/start.sh" "$WORK/work" > /dev/null
  cd "$WORK/work" || exit 1
}
