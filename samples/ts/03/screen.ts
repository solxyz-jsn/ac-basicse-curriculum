import type { Order } from './order-types.ts'

// #region screen
export function row(o: Order): string {
  const shipped = o.shippedOn ? o.shippedOn.slice(5) : '未出荷'
  return `${o.orderNo} ${o.customer} ${o.amount.toLocaleString('ja-JP')} 円 ${shipped}`
}
// #endregion screen
