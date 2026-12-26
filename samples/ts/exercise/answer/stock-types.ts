// 仕様書から作った。手で直さない
export type Stock = {
  /** 商品コード */
  code: string
  /** 在庫の数。棚卸しの差で、マイナスになることがある */
  quantity: number
  /** 販売中、販売終了 */
  status: 'ON_SALE' | 'DISCONTINUED'
  /** 最後に数が変わった日時 */
  updatedAt: string
}
export type Problem = {
  /** 人が読む説明 */
  title: string
  /** HTTP のステータス */
  status: number
  /** プログラムが見分ける印 */
  code: string
}
