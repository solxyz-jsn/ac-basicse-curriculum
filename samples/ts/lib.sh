# 型の検査と実行。各レッスンの .sh が読み込む
ROOT=$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)
[ -x "$ROOT/node_modules/.bin/tsc" ] || { echo "リポジトリの一番上で npm ci を動かす"; exit 1; }
# 検査:tsc ファイル…(共通の tsconfig.json の設定で、指定したファイルだけを見る)
check() {
  local files=() f
  for f in "$@"; do files+=("\"$PWD/$f\""); done
  local cfg; cfg=$(mktemp "$PWD/.tsconfig-XXXXXX"); mv "$cfg" "$cfg.json"
  (IFS=,; echo "{ \"extends\": \"$ROOT/samples/ts/tsconfig.json\", \"compilerOptions\": { ${OPTIONS} }, \"files\": [${files[*]}] }") > "$cfg.json"
  "$ROOT/node_modules/.bin/tsc" -p "$cfg.json" --pretty false; local rc=$?
  rm -f "$cfg.json"
  [ $rc = 0 ] && echo "型の誤りなし"
  return 0
}
run() { echo "\$ node $1"; node --disable-warning=ExperimentalWarning "$@"; }
