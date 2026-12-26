import type { Stock } from './stock-types.ts'

export function totalQuantity(stocks: Stock[]): number {
  return stocks.reduce((sum, s) => sum + s.quantity, 0)
}
export function statusLabel(status: Stock['status']): string {
  switch (status) {
    case 'ON_SALE': return '販売中'
    case 'DISCONTINUED': return '販売終了'
  }
}
/** 1 件もなければ undefined。画面で「-」と出すかどうかは、呼ぶ側が決める */
export function lastUpdated(stocks: Stock[]): string | undefined {
  return stocks[0]?.updatedAt.slice(0, 10)
}
/** 余裕の数を足しても、足りないか。入力欄の文字は、呼ぶ前に数にする */
export function shortage(stock: Stock, limit: number): boolean {
  return stock.quantity + limit < 0
}
