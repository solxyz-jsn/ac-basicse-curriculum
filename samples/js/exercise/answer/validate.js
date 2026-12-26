/** 検索条件の誤りを文で返す。なければ空文字 */
export function validate({ from, to }) {
  // yyyy-MM-dd の文字列は、そのまま比べると日付の順になる
  return from && to && from > to ? '受注日は、「から」を「まで」以前の日付にしてください' : ''
}
