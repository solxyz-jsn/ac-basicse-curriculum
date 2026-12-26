#!/usr/bin/env bash
cd "$(dirname "$0")"
echo "# 突き合わせる"
node match.mjs; echo "終了コード $?"
echo
echo "# 見送るものを、期限と理由を付けて書いた"
node match.mjs ./skip.json 2026-12-26; echo "終了コード $?"
echo
echo "# 3 か月後(見送りの期限が過ぎた)"
node match.mjs ./skip.json 2027-03-26 | grep '^×\|期限'
