-- 業務の表。reset.sh が、レッスンのはじめに作り直す
CREATE TABLE orders (
  order_no   text PRIMARY KEY,
  order_date date NOT NULL,
  customer   text NOT NULL,
  amount     integer NOT NULL
);
CREATE TABLE balances (
  customer text PRIMARY KEY,
  amount   integer NOT NULL
);
CREATE TABLE daily_sales (
  order_date date NOT NULL,
  customer   text NOT NULL,
  amount     integer NOT NULL,
  PRIMARY KEY (order_date, customer)
);
INSERT INTO balances VALUES ('C01', 0), ('C02', 0);
