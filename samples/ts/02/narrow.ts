// 調べた後は、型が絞られる
export function shippedLabel(shippedOn: string | undefined): string {
  // return shippedOn.replaceAll('-', '/')         ← ここでは、まだ undefined かもしれない
  if (shippedOn === undefined) return '未出荷'
  return shippedOn.replaceAll('-', '/')            // ここでは string
}
export function toAmount(input: string | number): number {
  return typeof input === 'string' ? Number(input.replaceAll(',', '')) : input
}
console.log(shippedLabel(undefined), shippedLabel('2026-12-01'), toAmount('12,000') + 500)
