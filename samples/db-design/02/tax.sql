-- 日によって値が変わるマスタ。税率を、適用を始める日と一緒に持つ
CREATE TABLE tax_rate (
    starts_on DATE         PRIMARY KEY,
    rate      NUMERIC(4,2) NOT NULL
);
INSERT INTO tax_rate VALUES ('2014-04-01', 0.08), ('2019-10-01', 0.10);

CREATE TABLE orders (order_no TEXT PRIMARY KEY, order_date DATE NOT NULL, amount INTEGER NOT NULL);
INSERT INTO orders VALUES ('A001', '2019-09-30', 1000), ('A002', '2019-10-01', 1000);

-- その受注の日までに始まったもののうち、いちばん新しいもの
SELECT o.order_no, o.order_date, t.rate, (o.amount * t.rate)::INTEGER AS 税額
FROM orders o
JOIN LATERAL (
    SELECT rate FROM tax_rate WHERE starts_on <= o.order_date ORDER BY starts_on DESC LIMIT 1
) t ON true
ORDER BY 1;
