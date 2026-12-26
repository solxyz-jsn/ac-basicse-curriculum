-- 事務用品を 10% 値上げする。受注明細の単価(受注時点の単価)は変わらない
BEGIN;

UPDATE product
   SET unit_price = unit_price * 1.1
 WHERE category = '事務用品';

SELECT product_code, category, unit_price FROM product ORDER BY product_code;
SELECT order_no, line_no, product_code, unit_price FROM order_line WHERE order_no = 'O001';

ROLLBACK;
