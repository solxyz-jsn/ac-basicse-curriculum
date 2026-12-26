/** 12000 → 12,000 円 */
export function format(amount) {
  return `${amount.toLocaleString('ja-JP')} 円`
}
