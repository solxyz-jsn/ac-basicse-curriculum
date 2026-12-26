. ../lib.sh
start_app
for path in field local; do
  note "/$path に、青葉、0.3 秒後に若松が来る"
  curl -s "$URL/$path" -G --data-urlencode name=青葉 > "$TMP/a" &
  A=$!
  sleep 0.3
  curl -s "$URL/$path" -G --data-urlencode name=若松 > "$TMP/b"
  wait $A
  echo "青葉さんの画面: $(cat "$TMP/a")"
  echo "若松さんの画面: $(cat "$TMP/b")"
done
