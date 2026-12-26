// 同じコードを、設定を変えて調べる
type Order = { orderNo: string; amount: number; shippedOn?: string }

export function first(orders: Order[]) {
  return orders[0].orderNo                       // 0 件だったら?
}
export function shipped(o: Order) {
  return o.shippedOn.slice(5)                    // まだ出荷していなかったら?
}
export function sum(list) {                      // list は何?
  return list.reduce((a, b) => a + b.amount, 0)
}
export function label(o: Order) {
  const old = o.orderNo                          // 使っていない
  if (o.amount > 0) return '売上'                // それ以外のときは?
}
