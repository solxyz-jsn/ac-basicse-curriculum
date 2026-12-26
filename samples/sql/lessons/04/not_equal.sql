-- 青葉商事以外の顧客のメールアドレス。email が NULL の北斗物産は出ない
SELECT customer_code, name, email
  FROM customer
 WHERE email <> 'aoba@example.com'
 ORDER BY customer_code;
