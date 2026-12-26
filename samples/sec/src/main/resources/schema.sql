DROP TABLE IF EXISTS sec_orders, sec_users;
CREATE TABLE sec_orders (
  order_no text PRIMARY KEY,
  owner    text NOT NULL,
  customer text NOT NULL,
  amount   integer NOT NULL
);
CREATE TABLE sec_users (
  id            text PRIMARY KEY,
  password_hash text NOT NULL
);
INSERT INTO sec_orders VALUES
  ('A001', 'sato', '青葉商事', 12000),
  ('A002', 'tanaka', 'みなと工業', 3500),
  ('A003', 'sato', 'ひかり物産', 800);
INSERT INTO sec_users VALUES ('sato', 'hash-of-sato'), ('admin', 'hash-of-admin');
