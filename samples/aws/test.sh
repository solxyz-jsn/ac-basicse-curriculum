#!/usr/bin/env bash
# .out と比べる。UPDATE=1 で書き直す。AWS のアカウントにはつながない
cd "$(dirname "$0")"
fail=0
one() {
  local out=$1; shift
  echo "-- $*"
  actual=$("$@" 2>&1)
  if [ -n "$UPDATE" ]; then printf '%s\n' "$actual" > "$out"
  else diff -u "$out" <(printf '%s\n' "$actual") || fail=1; fi
}
one 01/evaluate.out node 01/evaluate.mjs
one review.out node review.mjs template.yaml
one exercise/review.out node review.mjs exercise/bad.yaml
one exercise/answer/review.out node review.mjs exercise/answer/fixed.yaml
if command -v cfn-lint > /dev/null; then
  for f in template.yaml exercise/answer/fixed.yaml; do
    echo "-- cfn-lint $f"; cfn-lint -r ap-northeast-1 -t "$f" || fail=1
  done
  # 演習の bad.yaml は、エラーが 0 件(警告だけ)であること
  cfn-lint --non-zero-exit-code error -r ap-northeast-1 -t exercise/bad.yaml > /dev/null || fail=1
else
  echo "cfn-lint がないので、テンプレートの書き方の検査は飛ばした"
fi
exit $fail
