-- 引用符のない名前は、小文字になる
CREATE TABLE OrderItem (ItemName TEXT);
SELECT table_name FROM information_schema.tables WHERE table_schema = 'public';

-- 「"」を付けて作ると、いつまでも「"」が要る
CREATE TABLE "Orders" (id INTEGER);
SELECT * FROM Orders;
SELECT * FROM "Orders";
