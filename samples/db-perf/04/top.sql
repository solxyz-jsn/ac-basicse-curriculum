\pset footer off
CREATE EXTENSION pg_stat_statements;
CREATE INDEX orders_customer ON orders (customer_id);
ANALYZE orders;
SELECT pg_stat_statements_reset() IS NOT NULL AS "記録を消した";

\o /dev/null
-- 画面 A: 月の売上。1 日に 2 回だけ開かれる
SELECT sum(amount) FROM orders WHERE to_char(ordered_at, 'YYYY-MM') = '2025-04';
SELECT sum(amount) FROM orders WHERE to_char(ordered_at, 'YYYY-MM') = '2025-05';
-- 画面 B: 受注一覧 1,000 件。1 行ごとに、得意先と明細を問い合わせている
SELECT format('SELECT name FROM customers WHERE id = %s', customer_id) FROM orders WHERE id <= 1000 \gexec
SELECT format('SELECT count(*) FROM order_lines WHERE order_id = %s', id) FROM orders WHERE id <= 1000 \gexec
-- 画面 C: 得意先の受注
SELECT order_no FROM orders WHERE customer_id = 100;
\o

SELECT calls AS "回数", (shared_blks_hit + shared_blks_read) / calls AS "1 回のブロック",
       shared_blks_hit + shared_blks_read AS "合計のブロック", left(query, 62) AS "SQL"
FROM pg_stat_statements
WHERE query LIKE 'SELECT%' AND query NOT LIKE '%pg_stat%' AND query NOT LIKE '%format(%'
ORDER BY 3 DESC;
