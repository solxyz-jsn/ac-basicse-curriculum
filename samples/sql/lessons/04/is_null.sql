-- メールアドレスが未登録の顧客。NULL は = ではなく IS NULL で探す
SELECT customer_code, name
  FROM customer
 WHERE email IS NULL;
