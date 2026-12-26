// 動いている API を、仕様書のとおりか調べる:node drift.mjs [仕様書.yaml] [アドレス]
import { load, operations, schemaOf, validate } from '../api/lib.mjs'

const spec = load(process.argv[2] ?? new URL('../api/order.yaml', import.meta.url))
const base = process.argv[3] ?? spec.servers[0].url

// #region cases
// 仕様書の例から作った呼び出しに、失敗の場面を足す
const cases = operations(spec).map(({ method, path, op }) => {
  const params = op.parameters ?? []
  let url = path
  for (const p of params.filter((p) => p.in === 'path')) url = url.replace(`{${p.name}}`, p.example)
  return { method, url, op, want: Object.keys(op.responses)[0], body: op.requestBody?.content['application/json'].example }
})
const get = operations(spec).find((o) => o.op.operationId === 'getOrder')
cases.push({ method: 'get', url: '/orders/A999', op: get.op, want: '404' })
// #endregion cases

let total = 0
for (const c of cases) {
  const res = await fetch(base + c.url, { method: c.method.toUpperCase(), body: c.body && JSON.stringify(c.body), headers: { 'Content-Type': 'application/json' } })
  const ng = []
  if (String(res.status) !== c.want) ng.push(`ステータス: ${c.want} のはずが ${res.status}`)
  const schema = schemaOf(spec, c.op.responses[c.want])
  ng.push(...validate(spec, schema, await res.json()))
  console.log(`${ng.length ? '×' : '○'} ${c.method.toUpperCase()} ${c.url}`)
  ng.forEach((s) => console.log('    ' + s))
  total += ng.length
}
console.log(total ? `ずれ ${total} 件` : 'ずれなし')
process.exitCode = total ? 1 : 0
