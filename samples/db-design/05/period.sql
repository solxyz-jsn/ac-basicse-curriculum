-- 単価を、使う期間と一緒に持つ。終わりの日は「含まない」
CREATE EXTENSION btree_gist;
CREATE TABLE product_price (
    product_code TEXT,
    period       DATERANGE,
    unit_price   INTEGER NOT NULL,
    PRIMARY KEY (product_code, period WITHOUT OVERLAPS)  -- PostgreSQL 18 から
);
INSERT INTO product_price VALUES
    ('P001', '[2026-04-01,2026-10-01)', 200),
    ('P001', '[2026-10-01,2027-04-01)', 220),
    ('P001', '[2027-04-01,)',           250);

\echo '1. 日付を決めれば、単価が 1 つに決まる'
SELECT d::DATE AS 受注日, unit_price
FROM unnest(ARRAY['2026-09-30', '2026-10-01', '2027-04-01']::DATE[]) AS d
JOIN product_price ON product_code = 'P001' AND period @> d
ORDER BY 1;

\echo '2. 期間が重なる登録は、DB が断る'
INSERT INTO product_price VALUES ('P001', '[2026-12-01,2027-01-01)', 180);
