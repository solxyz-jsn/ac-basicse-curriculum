export type Order = { orderNo: string; customer: string; orderedOn: string; amount: number }
export type NewOrder = Omit<Order, 'orderNo'>
export type FieldError = { field: string; message: string }

// #region api
/** API の失敗。画面は、番号と中身を見て、見せ方を決める */
export class ApiError extends Error {
  status: number
  errors: FieldError[]
  constructor(status: number, title: string, errors: FieldError[] = []) {
    super(title)
    this.status = status
    this.errors = errors
  }
}

/** 通信は、全部ここを通す。失敗の見分けを、1 か所にまとめる */
async function call<T>(path: string, init?: RequestInit): Promise<T> {
  let res: Response
  try {
    res = await fetch(path, init)
  } catch (e) {
    if ((e as Error).name === 'AbortError') throw e              // こちらから取りやめた
    throw new ApiError(0, '通信できません。つながりを確かめて、もう一度試してください')
  }
  const body = await res.json().catch(() => ({}))
  if (!res.ok) throw new ApiError(res.status, body.title ?? 'サーバーで問題が起きました', body.errors)
  return body
}

export const searchOrders = (customer: string, signal?: AbortSignal) =>
  call<Order[]>('/api/orders?' + new URLSearchParams({ customer }), { signal })
export const getOrder = (orderNo: string) => call<Order>('/api/orders/' + encodeURIComponent(orderNo))
export const createOrder = (order: NewOrder) =>
  call<Order>('/api/orders', { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(order) })
// #endregion api
