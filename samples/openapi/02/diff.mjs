// 2 つの仕様書を比べ、いま使っている人を壊す変更を探す:node diff.mjs 前.yaml 後.yaml
import { load, operations, resolve, schemaOf } from '../api/lib.mjs'

const [before, after] = [load(process.argv[2]), load(process.argv[3])]
const out = []
const add = (bad, at, what) => out.push({ bad, at, what })

// #region compare
/** 向きで、壊れる変更が変わる。送るもの(request)は厳しくすると壊れ、返すもの(response)は減らすと壊れる */
function compare(a, b, request, at) {
  a = resolve(before, a)
  b = resolve(after, b)
  if (a.type !== b.type) return add(true, at, `型が ${a.type} から ${b.type} に変わった`)
  for (const v of b.enum ?? []) if (a.enum && !a.enum.includes(v)) add(!request, at, `値 ${v} が増えた`)
  for (const v of a.enum ?? []) if (b.enum && !b.enum.includes(v)) add(request, at, `値 ${v} がなくなった`)
  if (b.maxLength < a.maxLength) add(request, at, `長さの上限が ${a.maxLength} から ${b.maxLength} に縮んだ`)
  if (b.maxLength > a.maxLength) add(!request, at, `長さの上限が ${a.maxLength} から ${b.maxLength} に伸びた`)
  if (a.items) compare(a.items, b.items, request, at + '[]')
  const was = a.required ?? [], now = b.required ?? []
  for (const k of Object.keys({ ...a.properties, ...b.properties })) {
    const x = a.properties[k], y = b.properties[k]
    if (!y) add(!request, `${at}.${k}`, '項目がなくなった')
    else if (!x) add(request && now.includes(k), `${at}.${k}`, request && now.includes(k) ? '必須の項目が増えた' : '項目が増えた')
    else {
      if (request && !was.includes(k) && now.includes(k)) add(true, `${at}.${k}`, '必須になった')
      if (!request && was.includes(k) && !now.includes(k)) add(true, `${at}.${k}`, '必ずあるとは限らなくなった')
      compare(x, y, request, `${at}.${k}`)
    }
  }
}
// #endregion compare

const later = new Map(operations(after).map((o) => [o.method + o.path, o.op]))
for (const { method, path, op } of operations(before)) {
  const at = `${method.toUpperCase()} ${path}`
  const next = later.get(method + path)
  if (!next) { add(true, at, '操作がなくなった'); continue }
  const body = (o) => Object.values(o.requestBody?.content ?? {})[0]?.schema
  if (body(op) && body(next)) compare(body(op), body(next), true, `${at} 送る`)
  for (const code of Object.keys(op.responses)) {
    if (!next.responses[code]) { add(true, at, `${code} の返事がなくなった`); continue }
    compare(schemaOf(before, op.responses[code]), schemaOf(after, next.responses[code]), false, `${at} ${code}`)
  }
}
for (const o of out.sort((a, b) => b.bad - a.bad)) console.log(`${o.bad ? '× 壊れる  ' : '○ 壊れない'} ${o.at}: ${o.what}`)
const n = out.filter((o) => o.bad).length
console.log(`壊れる変更 ${n} 件`)
process.exitCode = n ? 1 : 0
