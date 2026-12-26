-- 受注を 1 件登録する。見出しと明細は 1 つのトランザクションで登録する
BEGIN;

INSERT INTO orders (order_no, customer_code, order_date, status)
VALUES ('O008', 'C004', DATE '2025-04-01', '受付');

INSERT INTO order_line (order_no, line_no, product_code, quantity, unit_price)
VALUES ('O008', 1, 'P001', 3, 3000),
       ('O008', 2, 'P003', 1, 1800);

SELECT order_no, customer_code, status, shipped_date FROM orders WHERE order_no = 'O008';

ROLLBACK;   -- 練習なので取り消す。本番の処理では COMMIT
