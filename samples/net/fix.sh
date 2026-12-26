#!/usr/bin/env bash
# 練習環境を、壊す前の状態に作り直す(最初の起動にも使う)
cd "$(dirname "$0")" || exit 1
if [ -f .quiz ]; then
  case "$(cat .quiz)" in
    1) echo "答え: pc の /etc/hosts に、web の古い IP アドレスが残っていた" ;;
    2) echo "答え: pc と web の間で、通信が捨てられていた(FW)" ;;
    3) echo "答え: Web サーバーのプロセスが止まっていた" ;;
    4) echo "答え: AP サーバーのプロセスが止まっていた" ;;
  esac
  rm .quiz
fi
docker compose up -d --force-recreate -t 1 > /dev/null 2>&1 || { echo "起動できませんでした。Docker が動いているか確かめてください" >&2; exit 1; }
for _ in 1 2 3 4 5 6 7 8 9 10; do
  docker compose exec -T pc wget -q -T 2 -O- http://web/orders > /dev/null 2>&1 && { echo "練習環境の準備ができました"; exit 0; }
  sleep 0.5
done
echo "web から応答がありません" >&2
exit 1
