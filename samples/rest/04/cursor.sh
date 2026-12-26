. ../lib.sh
note "続きの印(cursor)。同じように、途中で 6 が増えた"
first=$(curl -s "$URL/items"); echo "$first"
curl -s -o /dev/null -X POST "$URL/practice/items"
next=$(echo "$first" | sed 's/.*"nextCursor":"\([^"]*\)".*/\1/')
second=$(curl -s "$URL/items?cursor=$next"); echo "$second"
next=$(echo "$second" | sed 's/.*"nextCursor":"\([^"]*\)".*/\1/')
curl -s "$URL/items?cursor=$next"; echo
note "最後のページは、nextCursor が null"
note "でたらめな印"
call "$URL/items?cursor=abc"
