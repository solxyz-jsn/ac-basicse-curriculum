-- 顧客ごとの最新の受注 1 件
SELECT customer_code, order_no, order_date, status
  FROM (
        SELECT o.*,
               ROW_NUMBER() OVER (PARTITION BY customer_code
                                  ORDER BY order_date DESC, order_no DESC) AS rn
          FROM orders o
         WHERE customer_code IS NOT NULL
       ) t
 WHERE rn = 1
 ORDER BY customer_code;
