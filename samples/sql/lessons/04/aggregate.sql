-- COUNT(*) は行数、COUNT(列) は NULL でない値の数
SELECT COUNT(*) AS customers, COUNT(email) AS with_email
  FROM customer;

-- 該当する行がないと SUM は 0 ではなく NULL。帳票に出すなら COALESCE で 0 にする
SELECT SUM(l.quantity * l.unit_price)              AS april_amount,
       COALESCE(SUM(l.quantity * l.unit_price), 0) AS april_amount_or_zero
  FROM orders o
  JOIN order_line l ON l.order_no = o.order_no
 WHERE o.order_date >= DATE '2025-04-01'
   AND o.order_date <  DATE '2025-05-01';
