-- 後ろの空白。text と varchar は区別し、char は区別しない
SELECT 'abc' = 'abc  ' AS text_type, 'abc'::char(5) = 'abc  '::char(5) AS char_type;

CREATE TABLE product (code TEXT);
INSERT INTO product VALUES ('A01'), ('A01  ');
SELECT count(*) AS without_trim FROM product WHERE code = 'A01';
SELECT count(*) AS with_trim FROM product WHERE rtrim(code) = 'A01';
