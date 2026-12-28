# 各レッスンの .sh が読み込む。app の写しを作り、.yml の中身を手元で動かす
. "$(dirname "${BASH_SOURCE[0]}")/../utf8.sh"
ROOT=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
TMP=$(mktemp -d)
trap 'rm -rf "$TMP"' EXIT
note() { echo "# $*"; }
copy() { rm -rf "$TMP/app"; cp -R "$ROOT/app" "$TMP/app"; rm -rf "$TMP/app/target"; }
edit() { sed -i.bak "$1" "$TMP/app/src/main/java/com/example/ShippingFee.java"; rm "$TMP"/app/src/main/java/com/example/*.bak; }
flow() { DEPLOY_TO="$TMP/server" node "$ROOT/run.mjs" "$1" --event "$2" --dir "$TMP/app"; }
