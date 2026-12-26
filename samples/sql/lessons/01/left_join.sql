-- 顧客ごとの受注件数(取消を除く)。受注のない顧客も 0 件で出す
SELECT c.customer_code, c.name, COUNT(o.order_no) AS order_count
  FROM customer c
  LEFT JOIN orders o
         ON o.customer_code = c.customer_code
        AND o.status <> '取消'          -- 右側の表の条件は ON に書く
 GROUP BY c.customer_code, c.name
 ORDER BY c.customer_code;
