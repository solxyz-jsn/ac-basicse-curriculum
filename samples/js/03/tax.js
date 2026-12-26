const RATE_PERCENT = 10  // export していないので、このファイルの外からは見えない

/** 税込金額。1 円未満は切り捨てる */
export function withTax(amount) {
  return amount + Math.floor(amount * RATE_PERCENT / 100)
}
