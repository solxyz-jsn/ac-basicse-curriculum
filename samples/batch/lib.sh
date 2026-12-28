# バッチのサンプルの共通部分。各レッスンの .sh から読み込む
. "$(dirname "${BASH_SOURCE[0]}")/../utf8.sh"
ROOT=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
APP="$ROOT/target/app.jar"

# 練習用の DB を、まっさらに戻す
reset() {
  bash "$ROOT/../db-lab/run.sh" up || exit 1
  { echo 'SET client_min_messages = warning; DROP SCHEMA public CASCADE; CREATE SCHEMA public;'; cat "$ROOT/schema.sql"; } \
    | docker exec -i db-lab psql -X -q -U app -d lab
}

# ジョブを動かし、終了コードを出す
job() {
  echo "\$ job $*"
  java $JVM -Duser.language=ja -Dstdout.encoding=UTF-8 -jar "$APP" "$@" 2>&1
  code=$?
  echo "終了コード $code"
  echo
  return $code
}

# SQL の結果を出す
sql() {
  echo "\$ sql $1"
  docker exec -i db-lab psql -X -q -U app -d lab -c "$1"
}
