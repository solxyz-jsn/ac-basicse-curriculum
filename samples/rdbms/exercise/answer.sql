\ir /tmp/setup.sql
-- 1 移した後に画面から入った '' も、「ない」とみなす。できれば、入れるときに NULL にそろえる
SELECT name FROM member WHERE NULLIF(tel, '') IS NULL ORDER BY id;

-- 2 NULL があっても、全部を NULL にしない
SELECT concat(name, ' ', tel) AS label FROM member ORDER BY id;

-- 3 範囲で書くと、索引も使える
SELECT order_no FROM orders
WHERE ordered_at >= DATE '2026-12-08' AND ordered_at < DATE '2026-12-09' ORDER BY order_no;

-- 4 同じ金額があったときの順番も決めておく
SELECT order_no, amount FROM orders ORDER BY amount DESC, order_no LIMIT 2;

-- 5 標準の書き方
SELECT m.name, o.order_no FROM member m LEFT JOIN orders o ON o.member_id = m.id ORDER BY m.id, o.order_no;

-- 6 標準の書き方。NULL は ELSE になる
SELECT order_no, CASE status WHEN '1' THEN '受付' WHEN '2' THEN '出荷' ELSE '不明' END AS status_name
FROM orders ORDER BY order_no;

-- 7 今の日時は、毎回変わるので、型だけを出す
SELECT nextval('order_seq') AS next_no, pg_typeof(LOCALTIMESTAMP(0)) AS now_type;
