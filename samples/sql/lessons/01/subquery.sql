-- 一度も受注のない顧客
SELECT c.customer_code, c.name
  FROM customer c
 WHERE NOT EXISTS (
         SELECT 1
           FROM orders o
          WHERE o.customer_code = c.customer_code)
 ORDER BY c.customer_code;
