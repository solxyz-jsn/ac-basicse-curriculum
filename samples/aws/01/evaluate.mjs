// IAM の判定の順番をまねる、教材用の小さな道具。AWS にはつながない
// まねるもの: Action と Resource の一致(* を含む)、拒否が許可より強いこと、書いていなければ拒否
// まねないもの: Condition、バケットの側のポリシー、組織全体の制限(SCP)、アクセス許可の境界
import { readFileSync } from 'node:fs'

const load = (name) => JSON.parse(readFileSync(new URL(`./policies/${name}.json`, import.meta.url), 'utf8')).Statement
const match = (pattern, value) =>
  new RegExp('^' + pattern.split('*').map((s) => s.replace(/[.+?^${}()|[\]\\]/g, '\\$&')).join('.*') + '$', 'i').test(value)

// #region evaluate
/** 全部のポリシーを集めて、1 つの操作を判定する */
function evaluate(policies, action, resource) {
  const hits = policies.flatMap(load).filter((s) =>
    [s.Action].flat().some((a) => match(a, action)) && [s.Resource].flat().some((r) => match(r, resource)))

  const deny = hits.find((s) => s.Effect === 'Deny')
  if (deny) return `× 拒否(${deny.Sid} で、はっきり禁止)`        // 1 拒否が 1 つでもあれば、終わり
  const allow = hits.find((s) => s.Effect === 'Allow')
  if (allow) return `○ 許可(${allow.Sid})`                       // 2 許可があれば、できる
  return '× 拒否(どこにも許可がない)'                            // 3 書いていないことは、できない
}
// #endregion evaluate

const dev = 'arn:aws:s3:::example-order-dev'
const show = (policies, action, resource) =>
  console.log(`  ${action} ${resource.replace('arn:aws:s3:::', '')}\n    ${evaluate(policies, action, resource)}`)

console.log('# 開発者(developer)')
show(['developer'], 's3:GetObject', `${dev}/2026/12/order.csv`)
show(['developer'], 's3:DeleteObject', `${dev}/2026/12/order.csv`)
show(['developer'], 's3:DeleteObject', `${dev}/invoice/0001.pdf`)
show(['developer'], 's3:GetObject', 'arn:aws:s3:::example-order-prod/2026/12/order.csv')
show(['developer'], 's3:ListBucket', dev)
console.log('# 一覧の許可を、/* に付けた(wrong-list)')
show(['wrong-list'], 's3:ListBucket', dev)
console.log('# 管理者の許可も足した(developer + admin)')
show(['developer', 'admin'], 's3:GetObject', 'arn:aws:s3:::example-order-prod/2026/12/order.csv')
show(['developer', 'admin'], 's3:DeleteObject', `${dev}/invoice/0001.pdf`)
