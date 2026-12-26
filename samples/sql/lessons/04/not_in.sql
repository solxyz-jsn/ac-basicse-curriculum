-- 受注のない顧客を NOT IN で探すと 0 件になる。サブクエリの結果に NULL(店頭販売)があるため
SELECT customer_code, name
  FROM customer
 WHERE customer_code NOT IN (SELECT customer_code FROM orders);

-- NOT EXISTS なら、NULL があっても正しく探せる
SELECT c.customer_code, c.name
  FROM customer c
 WHERE NOT EXISTS (SELECT 1 FROM orders o WHERE o.customer_code = c.customer_code);
