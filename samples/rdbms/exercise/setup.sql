CREATE TABLE member (id INTEGER PRIMARY KEY, name TEXT, tel TEXT);
INSERT INTO member VALUES (1, '佐藤', '03-1111-1111'), (2, '鈴木', NULL), (3, '高橋', '');
CREATE TABLE orders (order_no TEXT PRIMARY KEY, member_id INTEGER, amount INTEGER, status TEXT, ordered_at TIMESTAMP(0));
INSERT INTO orders VALUES
  ('A001', 1, 3000, '1', '2026-12-08 09:15:00'),
  ('A002', 1, 8000, '2', '2026-12-08 23:59:59'),
  ('A003', 2, 5000, NULL, '2026-12-09 00:00:00');
CREATE SEQUENCE order_seq START 4;
