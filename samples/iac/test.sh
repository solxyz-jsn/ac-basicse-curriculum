#!/usr/bin/env bash
# 各レッスンの <名前>.sh を動かし、.out と比べる。UPDATE=1 で書き直す。AWS のアカウントにはつながない
cd "$(dirname "$0")"
fail=0
tmp=$(mktemp -d); trap 'rm -rf "$tmp"' EXIT
# Terraform は互いに関係のないものを同時に作るので、行の順番は入れ替わる。並べ替えてから比べる
compare() {
  if [ -n "$UPDATE" ]; then cp "$2" "$1"; else diff -u <(sort "$1") <(sort "$2") || { echo "違う: $1"; fail=1; }; fi
}
# 部品の取得を先に 1 回だけ済ませる。その後は、フォルダが分かれているので同時に動かせる
(cd 01 && bash -c '. ../lib.sh' fetch) || exit 1
scripts=(0[134]/*.sh)
for script in "${scripts[@]}"; do
  (cd "$(dirname "$script")" && bash "$(basename "$script")" > "$tmp/${script//\//-}" 2>&1) &
done
bash exercise/check.sh > "$tmp/before" 2>&1 &
wait
for script in "${scripts[@]}"; do echo "-- $script"; compare "${script%.sh}.out" "$tmp/${script//\//-}"; done
echo "-- 02"
[ -d 02/node_modules ] || (cd 02 && npm ci --silent) || exit 1
(cd 02 && node app.mjs) > "$tmp/app" 2>&1
compare 02/app.out "$tmp/app"
if command -v cfn-lint > /dev/null; then cfn-lint -r ap-northeast-1 -t 02/queue.yaml || fail=1; fi
echo "-- exercise"
compare exercise/before.out "$tmp/before"
bash exercise/check.sh answer || fail=1
exit $fail
