. ../lib.sh
note "ページ番号。1 ページ目を見た後に、お知らせ 6 が増えた"
curl -s "$URL/items-by-page?page=1"; echo
curl -s -o /dev/null -X POST "$URL/practice/items"
curl -s "$URL/items-by-page?page=2"; echo
note "お知らせ 4 が、2 回出た"
