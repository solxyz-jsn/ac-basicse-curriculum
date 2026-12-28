// terraform show -json の結果を読み、消える・作り直しになるものを見つけたら止める
import { readFileSync } from 'node:fs'

const PROTECTED = ['terraform_data']  // 本物なら aws_db_instance、aws_s3_bucket など、データを持つもの
const { resource_changes: changes = [] } = JSON.parse(readFileSync(0, 'utf8'))
let stop = false
for (const { address, type, change } of changes) {
  const actions = change.actions.join('+')
  if (actions === 'no-op') continue
  const danger = change.actions.includes('delete') && PROTECTED.includes(type)
  if (danger) stop = true
  console.log(`${danger ? '×' : '○'} ${address}: ${actions}`)
}
console.log(stop ? '止める: データを持つものが消える。理由と手順を確かめる' : '続けてよい')
process.exit(stop ? 1 : 0)
