-- 設計書を信じる前に、データに聞く
SELECT rank, count(*) FROM old_customer GROUP BY rank ORDER BY rank;

SELECT upper(code) AS code, count(*) FROM old_customer GROUP BY upper(code) HAVING count(*) > 1;

SELECT code, joined FROM old_customer WHERE NOT pg_input_is_valid(joined, 'date');

SELECT o.no, o.code FROM old_order o
WHERE NOT EXISTS (SELECT 1 FROM old_customer c WHERE c.code = o.code) ORDER BY o.no;

SELECT no, amount FROM old_order WHERE NOT pg_input_is_valid(amount, 'integer');
