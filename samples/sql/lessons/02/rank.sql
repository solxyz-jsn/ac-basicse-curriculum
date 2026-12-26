-- 商品別の販売数量の順位(取消を除く)。同数のときの付け方が関数で違う
WITH sold AS (
    SELECT l.product_code, SUM(l.quantity) AS quantity
      FROM order_line l
      JOIN orders o ON o.order_no = l.order_no
     WHERE o.status <> '取消'
     GROUP BY l.product_code
)
SELECT product_code, quantity,
       ROW_NUMBER() OVER (ORDER BY quantity DESC) AS row_number,
       RANK()       OVER (ORDER BY quantity DESC) AS rank,
       DENSE_RANK() OVER (ORDER BY quantity DESC) AS dense_rank
  FROM sold
 ORDER BY quantity DESC, product_code;
