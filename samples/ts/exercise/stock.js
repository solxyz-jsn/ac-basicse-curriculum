// 在庫の画面の計算
export function totalQuantity(stocks) {
  return stocks.reduce((sum, s) => sum + s.quantitiy, 0)
}
export function statusLabel(status) {
  if (status === 'ON_SALE') return '販売中'
  if (status === 'DISCONTINUE') return '販売終了'
}
export function lastUpdated(stocks) {
  return stocks[0].updatedAt.slice(0, 10)
}
export function shortage(stock, inputLimit) {
  return stock.quantity + inputLimit < 0    // inputLimit は、入力欄の文字のまま
}
