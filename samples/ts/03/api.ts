import type { Order } from './order-types.ts'

// #region cast
/** 型を「信じて」と言っただけ。中身は調べていない */
export function trust(json: string): Order {
  return JSON.parse(json) as Order
}
// #endregion cast

// #region guard
/** 本当にその形かを、動いているときに調べる */
export function isOrder(v: unknown): v is Order {
  if (typeof v !== 'object' || v === null) return false
  const o = v as Record<string, unknown>
  return typeof o.orderNo === 'string' && typeof o.customer === 'string' && typeof o.amount === 'number'
}
export function parseOrder(json: string): Order {
  const v: unknown = JSON.parse(json)
  if (!isOrder(v)) throw new Error('受注の形ではない返事: ' + json.slice(0, 60))
  return v
}
// #endregion guard
