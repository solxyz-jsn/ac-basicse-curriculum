CREATE TABLE payments (
  payment_no text PRIMARY KEY,
  paid_on    date NOT NULL,
  customer   text NOT NULL REFERENCES balances,
  amount     integer NOT NULL
);
