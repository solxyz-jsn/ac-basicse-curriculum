export type Stock = { code: string; name: string; quantity: number }
export class ApiError extends Error {
  status: number
  errors: { field: string; message: string }[]
  constructor(status: number, title: string, errors = []) {
    super(title)
    this.status = status
    this.errors = errors
  }
}
async function call<T>(path: string, init?: RequestInit): Promise<T> {
  const res = await fetch(path, init).catch((e) => {
    throw e.name === 'AbortError' ? e : new ApiError(0, '通信できません')
  })
  const body = await res.json().catch(() => ({}))
  if (!res.ok) throw new ApiError(res.status, body.title ?? 'サーバーで問題が起きました', body.errors)
  return body
}
export const search = (name: string, signal: AbortSignal) => call<Stock[]>('/api/stocks?' + new URLSearchParams({ name }), { signal })
export const create = (s: Stock) => call<Stock>('/api/stocks', { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(s) })
