-- 受付中の受注 O004 を出荷済にする。更新前に、WHERE で何件が対象になるかを確かめる
BEGIN;

SELECT order_no, status, shipped_date FROM orders WHERE order_no = 'O004' AND status = '受付';

UPDATE orders
   SET status = '出荷済',
       shipped_date = DATE '2025-03-03'
 WHERE order_no = 'O004'
   AND status = '受付';

SELECT order_no, status, shipped_date FROM orders WHERE order_no = 'O004';

ROLLBACK;
