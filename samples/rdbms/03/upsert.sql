-- 「なければ入れ、あれば足す」。MySQL では ON DUPLICATE KEY UPDATE と書く
CREATE TABLE stock (product_code TEXT PRIMARY KEY, quantity INTEGER NOT NULL);
INSERT INTO stock VALUES ('P001', 10);
INSERT INTO stock VALUES ('P001', 5), ('P002', 7)
ON CONFLICT (product_code) DO UPDATE SET quantity = stock.quantity + EXCLUDED.quantity;
SELECT * FROM stock ORDER BY product_code;
