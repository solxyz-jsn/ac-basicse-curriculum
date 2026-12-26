. ../lib.sh
start_app
run curl -s -c aoba.txt -d user=aoba "$URL/login"
note "1 つ目のタブで青葉、2 つ目のタブで若松を検索する"
run curl -s -b aoba.txt "$URL/search?customer=aoba"
run curl -s -b aoba.txt "$URL/search?customer=wakamatsu"
note "1 つ目のタブに戻って「CSV 出力」を押す"
run curl -s -b aoba.txt "$URL/search?output=csv"
