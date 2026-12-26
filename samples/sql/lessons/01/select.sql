-- 東京都と大阪府の顧客を、顧客コード順に
SELECT customer_code, name, prefecture
  FROM customer
 WHERE prefecture IN ('東京都', '大阪府')
 ORDER BY customer_code;
