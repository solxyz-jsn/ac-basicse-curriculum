-- Oracle の DATE には、時刻も入っている。名前につられて PostgreSQL の date にすると、時刻が消える
CREATE TABLE orders (order_no TEXT, as_date DATE, as_timestamp TIMESTAMP(0));
INSERT INTO orders VALUES ('A001', '2026-12-08 09:15:00', '2026-12-08 09:15:00'),
                          ('A002', '2026-12-08 15:30:00', '2026-12-08 15:30:00');
SELECT * FROM orders ORDER BY order_no;

-- 時刻が入っていると、「= 日付」では見つからない(0 時ちょうどだけを探している)
SELECT count(*) AS equal_day FROM orders WHERE as_timestamp = DATE '2026-12-08';
SELECT count(*) AS in_day FROM orders
WHERE as_timestamp >= DATE '2026-12-08' AND as_timestamp < DATE '2026-12-09';
