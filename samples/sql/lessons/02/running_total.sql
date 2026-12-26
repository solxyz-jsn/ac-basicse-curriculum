-- 顧客ごとの月別売上と、その顧客の累計(取消と店頭販売を除く)
WITH monthly AS (
    SELECT o.customer_code,
           to_char(o.order_date, 'YYYY-MM') AS month,
           SUM(l.quantity * l.unit_price)   AS amount
      FROM orders o
      JOIN order_line l ON l.order_no = o.order_no
     WHERE o.status <> '取消'
       AND o.customer_code IS NOT NULL
     GROUP BY o.customer_code, month
)
SELECT customer_code, month, amount,
       SUM(amount) OVER (PARTITION BY customer_code ORDER BY month) AS running_total
  FROM monthly
 ORDER BY customer_code, month;
