-- 移さないものを、だまって捨てない。理由と一緒に残す
CREATE TABLE reject (source text, key text, reason text);

-- 決まり 1: コードは大文字にそろえる。重なったら、電話番号のあるほうを残す(6/12 営業課長)
-- 決まり 2: 区分は 1 = GOLD、2 = NORMAL。9 は「取引停止」で、NORMAL にして移す(6/12 営業課長)
-- 決まり 3: 名前が「テスト」のものは移さない(6/12 総務)
-- 決まり 4: 暦にない加入日は、空にする(6/12 総務)
WITH ranked AS (
  SELECT *, row_number() OVER (PARTITION BY upper(code) ORDER BY (tel = ''), code) AS n FROM old_customer
), rejected AS (
  INSERT INTO reject
  SELECT 'customer', code, CASE WHEN name = 'テスト' THEN '試験用のデータ' ELSE 'コードの重なり' END
  FROM ranked WHERE name = 'テスト' OR n > 1
)
INSERT INTO customer
SELECT upper(code), name, nullif(regexp_replace(tel, '[^0-9]', '', 'g'), ''),
       CASE rank WHEN '1' THEN 'GOLD' WHEN '2' THEN 'NORMAL' WHEN '9' THEN 'NORMAL' END,
       CASE WHEN pg_input_is_valid(joined, 'date') THEN joined::date END
FROM ranked WHERE name <> 'テスト' AND n = 1;

INSERT INTO reject
SELECT 'orders', no, CASE WHEN NOT pg_input_is_valid(amount, 'integer') THEN '金額が数字でない' ELSE '得意先がない: ' || code END
FROM old_order o
WHERE NOT pg_input_is_valid(amount, 'integer') OR NOT EXISTS (SELECT 1 FROM customer c WHERE c.code = upper(o.code));

INSERT INTO orders
SELECT no::int, upper(code), amount::int FROM old_order o
WHERE pg_input_is_valid(amount, 'integer') AND EXISTS (SELECT 1 FROM customer c WHERE c.code = upper(o.code));

SELECT code, name, tel, rank, joined FROM customer ORDER BY code;
SELECT * FROM reject ORDER BY source, key;
-- 件数の確認: 移行元 = 移行先 + 移さなかったもの
SELECT 'customer' AS table, (SELECT count(*) FROM old_customer) AS old, (SELECT count(*) FROM customer) AS new,
       (SELECT count(*) FROM reject WHERE source = 'customer') AS rejected
UNION ALL
SELECT 'orders', (SELECT count(*) FROM old_order), (SELECT count(*) FROM orders),
       (SELECT count(*) FROM reject WHERE source = 'orders');
-- 金額の確認: 件数が合っていても、値が違うことがある
SELECT (SELECT sum(amount::int) FROM old_order WHERE pg_input_is_valid(amount, 'integer')) AS old_total,
       (SELECT sum(amount) FROM orders) AS new_total,
       (SELECT sum(amount::int) FROM old_order JOIN reject ON source = 'orders' AND key = no
        WHERE pg_input_is_valid(amount, 'integer')) AS rejected_total;
