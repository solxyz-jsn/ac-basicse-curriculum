. ../lib.sh
start_app
note "だれか分からない"
web "$URL/orders/A001"
note "佐藤(担当者)が、自分の受注を見る"
web -u sato:sato-pass "$URL/orders/A001"
note "佐藤が、URL の番号を A002(田中の受注)に変える"
web -u sato:sato-pass "$URL/orders/A002"
note "佐藤が、承認の URL を直接呼ぶ。画面にボタンは出ていない"
web -u sato:sato-pass -X POST "$URL/orders/A001/approval"
note "鈴木(課長)が承認する"
web -u suzuki:suzuki-pass -X POST "$URL/orders/A001/approval"
note "設定に書き忘れた URL"
web -u suzuki:suzuki-pass "$URL/reports/sales"
