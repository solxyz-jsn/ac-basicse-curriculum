-- 受注と顧客名。顧客が対応しない受注(店頭販売)と、受注のない顧客は出ない
SELECT o.order_no, o.order_date, c.name
  FROM orders o
  JOIN customer c ON c.customer_code = o.customer_code
 ORDER BY o.order_no;
