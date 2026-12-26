-- MySQL のはじめの比べ方(utf8mb4_0900_ai_ci)に似たものを、PostgreSQL で作る
-- 大文字と小文字、濁点、ひらがなとカタカナを区別しない
CREATE COLLATION like_mysql (provider = icu, locale = 'und-u-ks-level1', deterministic = false);

SELECT a, b, a = b AS postgres, a = b COLLATE like_mysql AS like_mysql
FROM (VALUES ('abc', 'ABC'), ('ハハ', 'パパ'), ('びよういん', 'ビヨウイン'), ('佐藤', '斎藤')) AS t(a, b);

-- 一意の決まりにも効く
CREATE TABLE member (login_id TEXT COLLATE like_mysql UNIQUE);
INSERT INTO member VALUES ('Sato');
INSERT INTO member VALUES ('sato');
