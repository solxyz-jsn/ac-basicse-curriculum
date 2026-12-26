-- 月別の受注件数と売上(取消を除く)
SELECT to_char(o.order_date, 'YYYY-MM')   AS month,
       COUNT(DISTINCT o.order_no)          AS order_count,
       SUM(l.quantity * l.unit_price)      AS amount
  FROM orders o
  JOIN order_line l ON l.order_no = o.order_no
 WHERE o.status <> '取消'
 GROUP BY month
 ORDER BY month;
