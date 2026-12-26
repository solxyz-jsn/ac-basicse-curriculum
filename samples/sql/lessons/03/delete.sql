-- 取消の受注 O005 を削除する。明細を先に消す(外部キーがあるため)
BEGIN;

DELETE FROM order_line WHERE order_no = 'O005';
DELETE FROM orders     WHERE order_no = 'O005';

ROLLBACK;
