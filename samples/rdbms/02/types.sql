-- 商品コードは文字。数字と比べると、止まる
CREATE TABLE product (code TEXT PRIMARY KEY, name TEXT);
INSERT INTO product VALUES ('0012', 'ノート'), ('12', 'ペン');
SELECT * FROM product WHERE code = 12;
SELECT * FROM product WHERE code = '0012';
