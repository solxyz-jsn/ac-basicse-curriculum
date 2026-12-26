# 2026-12-18 の 1 日分のログを作る。毎回同じ内容になる
awk 'BEGIN {
  seed = 20261218
  split("本社 大阪 名古屋 福岡", place, " ")
  t = 9 * 3600
  while (t < 18 * 3600) {
    t += 6 + rnd(14)
    n++
    id = sprintf("req-%05d", n)
    if (rnd(3) == 0) {
      put(t, 10 + rnd(900), "INFO  [" id "] OrderController - 受注一覧を表示しました branch=" place[1 + rnd(4)])
      continue
    }
    put(t, 10 + rnd(400), "INFO  [" id "] OrderController - 受注登録を受け付けました")
    if (!invalid && t > 9 * 3600 + 900) {
      invalid = 1
      put(t, 500, "ERROR [" id "] OrderController - 数量が正しくありません quantity=-1")
    } else if (t >= hms(14, 31, 37) && t < hms(14, 40, 40)) {
      put(t + 30, 420 + rnd(500), "ERROR [" id "] OrderService - 受注を登録できませんでした\001" \
        "java.sql.SQLTransientConnectionException: order-pool - Connection is not available, request timed out after 30000ms\001" \
        "\tat com.example.order.OrderRepository.insert(OrderRepository.java:41)\001" \
        "\tat com.example.order.OrderService.register(OrderService.java:58)")
    } else {
      put(t, 500 + rnd(480), "INFO  [" id "] OrderService - 受注を登録しました orderId=" 48000 + n)
    }
  }
  put(hms(14, 27, 30), 4, "INFO  [batch-1] MonthlyReport - 月次集計を開始しました")
  put(hms(14, 29, 12), 310, "WARN  [pool] ConnectionPool - 接続の空きが少なくなっています idle=2")
  put(hms(14, 31, 5), 128, "WARN  [pool] ConnectionPool - 接続の空きがありません idle=0")
  put(hms(14, 40, 55), 871, "INFO  [batch-1] MonthlyReport - 月次集計を終了しました")
}
function rnd(n) { seed = seed * 16807 % 2147483647; return int(seed / 1000) % n }
function hms(h, m, s) { return h * 3600 + m * 60 + s }
function put(t, ms, text) { printf "2026-12-18 %02d:%02d:%02d.%03d %s\n", t / 3600, t % 3600 / 60, t % 60, ms, text }
' | LC_ALL=C sort -s -k1,2 | tr '\001' '\n'
