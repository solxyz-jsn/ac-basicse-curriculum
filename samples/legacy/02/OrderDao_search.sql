SELECT order_no, customer, amount
FROM orders
/*BEGIN*/WHERE
  /*IF customer != null*/customer LIKE /*customer*/'青葉%'/*END*/
  /*IF minAmount != null*/AND amount >= /*minAmount*/10000/*END*/
/*END*/
ORDER BY order_no
