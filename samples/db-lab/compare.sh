# 各レッスンの .sql と .steps を動かし、.out と比べる。db-design と tx の test.sh が読み込む
# UPDATE=1 で .out を書き直す。環境が動いていなかったときだけ、最後に片付ける
LAB=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
compare_all() {
  local fail=0 f out actual running
  running=$(docker ps -q -f 'name=^db-lab$')
  for f in "$@"; do
    out=${f%.*}.out
    echo "-- $f"
    actual=$(bash "$LAB/run.sh" "$f")
    if [ -n "$UPDATE" ]; then printf '%s\n' "$actual" > "$out"
    else diff -u "$out" <(printf '%s\n' "$actual") || fail=1; fi
  done
  [ -n "$running" ] || [ -n "$KEEP" ] || bash "$LAB/run.sh" stop > /dev/null
  return $fail
}
