SELECT order_no, customer_code, order_date, status
FROM orders
WHERE
/*%if customerCode != null */
  customer_code = /* customerCode */'C01'
/*%end */
/*%if from != null */
  AND order_date >= /* from */'2026-12-01'
/*%end */
ORDER BY order_no
