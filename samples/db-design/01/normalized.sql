-- 第 3 正規形。1 つの事実を、1 か所だけに書く
CREATE TABLE customer (
    customer_code TEXT PRIMARY KEY,
    name          TEXT NOT NULL
);
CREATE TABLE product (
    product_code TEXT    PRIMARY KEY,
    name         TEXT    NOT NULL,
    unit_price   INTEGER NOT NULL
);
CREATE TABLE orders (
    order_no      TEXT PRIMARY KEY,
    order_date    DATE NOT NULL,
    customer_code TEXT NOT NULL REFERENCES customer
);
CREATE TABLE order_line (
    order_no     TEXT    REFERENCES orders,
    line_no      INTEGER,
    product_code TEXT    NOT NULL REFERENCES product,
    quantity     INTEGER NOT NULL CHECK (quantity > 0),
    unit_price   INTEGER NOT NULL,  -- 受注したときの単価。商品の今の単価とは、別の事実
    PRIMARY KEY (order_no, line_no)
);

INSERT INTO customer VALUES ('C01', '青葉商事'), ('C02', '若松工業');
INSERT INTO product VALUES ('P001', 'ノート', 200), ('P002', 'ペン', 120), ('P003', 'はさみ', 800), ('P004', '封筒', 50);
INSERT INTO orders VALUES ('A001', '2026-12-01', 'C01'), ('A002', '2026-12-03', 'C02'), ('A003', '2026-12-05', 'C01');
INSERT INTO order_line VALUES ('A001', 1, 'P001', 10, 200), ('A001', 2, 'P002', 5, 120), ('A002', 1, 'P001', 3, 200), ('A003', 1, 'P003', 1, 800);

\echo '1. 社名を直すのは 1 行。どの受注から見ても、新しい名前になる'
UPDATE customer SET name = '青葉ホールディングス' WHERE customer_code = 'C01';
SELECT o.order_no, c.name FROM orders o JOIN customer c USING (customer_code) ORDER BY 1;

\echo '2. ノートを値上げしても、受け付けた金額は変わらない'
UPDATE product SET unit_price = 250 WHERE product_code = 'P001';
SELECT l.order_no, p.name, l.unit_price AS 受注時, p.unit_price AS 今
FROM order_line l JOIN product p USING (product_code) WHERE product_code = 'P001' ORDER BY 1;

\echo '3. 登録していない得意先の受注は、DB が断る'
INSERT INTO orders VALUES ('A004', '2026-12-08', 'C99');
