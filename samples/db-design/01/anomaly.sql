-- 受注の Excel を、そのまま 1 つの表にした
CREATE TABLE order_sheet (
    order_no      TEXT,
    order_date    DATE,
    customer_code TEXT,
    customer_name TEXT,
    product_code  TEXT,
    product_name  TEXT,
    quantity      INTEGER
);
INSERT INTO order_sheet VALUES
    ('A001', '2026-12-01', 'C01', '青葉商事', 'P001', 'ノート', 10),
    ('A001', '2026-12-01', 'C01', '青葉商事', 'P002', 'ペン',    5),
    ('A002', '2026-12-03', 'C02', '若松工業', 'P001', 'ノート',  3),
    ('A003', '2026-12-05', 'C01', '青葉商事', 'P003', 'はさみ',  1);

\echo '1. 社名が変わったので、最新の受注だけを直した'
UPDATE order_sheet SET customer_name = '青葉ホールディングス' WHERE order_no = 'A003';
SELECT DISTINCT customer_code, customer_name FROM order_sheet WHERE customer_code = 'C01' ORDER BY 2;

\echo '2. 受注 A003 を消したら、はさみという商品がなくなった'
DELETE FROM order_sheet WHERE order_no = 'A003';
SELECT DISTINCT product_code, product_name FROM order_sheet ORDER BY 1;

\echo '3. まだ注文のない商品を登録するには、受注の列を空にするしかない'
INSERT INTO order_sheet (product_code, product_name) VALUES ('P004', '封筒');
SELECT * FROM order_sheet WHERE product_code = 'P004';
