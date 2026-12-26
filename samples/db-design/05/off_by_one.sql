-- 開始日と終了日を 2 つの列に持つ、よくある形
CREATE TABLE product_price (product_code TEXT, from_date DATE, to_date DATE, unit_price INTEGER);
INSERT INTO product_price VALUES
    ('P001', '2026-04-01', '2026-10-01', 200),
    ('P001', '2026-10-01', '9999-12-31', 220);

\echo '1. 両端を含む BETWEEN。10/1 の受注が 2 行になり、売上が倍になる'
SELECT unit_price FROM product_price WHERE DATE '2026-10-01' BETWEEN from_date AND to_date;

\echo '2. 終わりの日を含まないと決めれば、1 行になる'
SELECT unit_price FROM product_price WHERE from_date <= DATE '2026-10-01' AND DATE '2026-10-01' < to_date;
