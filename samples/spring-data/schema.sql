-- 全レッスンの共通の表。アプリの起動のたびに作り直す
DROP TABLE IF EXISTS order_lines, orders, customers;

CREATE TABLE customers (
  code text PRIMARY KEY,
  name text NOT NULL
);
CREATE TABLE orders (
  order_no      text PRIMARY KEY,
  customer_code text NOT NULL REFERENCES customers,
  order_date    date NOT NULL,
  status        text NOT NULL,
  version       integer NOT NULL DEFAULT 1
);
CREATE TABLE order_lines (
  order_no text NOT NULL REFERENCES orders,
  line_no  integer NOT NULL,
  product  text NOT NULL,
  quantity integer NOT NULL,
  PRIMARY KEY (order_no, line_no)
);

INSERT INTO customers VALUES ('C01', '青葉商事'), ('C02', 'みなと工業'), ('C03', 'ひかり物産');
INSERT INTO orders (order_no, customer_code, order_date, status) VALUES
  ('A001', 'C01', '2026-12-01', 'RECEIVED'),
  ('A002', 'C02', '2026-12-02', 'SHIPPED'),
  ('A003', 'C01', '2026-12-03', 'RECEIVED'),
  ('A004', 'C03', '2026-12-04', 'CANCELED');
INSERT INTO order_lines VALUES
  ('A001', 1, 'ノート', 10), ('A001', 2, 'ペン', 5),
  ('A002', 1, 'ノート', 3),
  ('A003', 1, 'ペン', 20), ('A003', 2, '消しゴム', 8),
  ('A004', 1, 'ノート', 1);
