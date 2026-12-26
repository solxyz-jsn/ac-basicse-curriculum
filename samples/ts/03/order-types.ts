// 仕様書から作った。手で直さない
export type Order = {
  /** 受注番号 */
  orderNo: string
  /** 顧客名 */
  customer: string
  /** 受注日 */
  orderedOn: string
  /** 金額(税抜き、円) */
  amount: number

  status: Status
  /** 出荷日。出荷するまでは項目がない */
  shippedOn?: string
}
export type Status = 'RECEIVED' | 'SHIPPED' | 'CANCELLED'
export type NewOrder = {
  /** 顧客名 */
  customer: string
  /** 受注日 */
  orderedOn: string
  /** 金額(税抜き、円) */
  amount: number
}
export type Problem = {
  /** 人が読む説明 */
  title: string
  /** HTTP のステータス */
  status: number
  /** 呼ぶ側のプログラムが見分ける印 */
  code: string
}
