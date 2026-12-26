// 仕様書の書き漏れを探す:node lint.mjs 仕様書.yaml
import { load, operations, resolve } from '../api/lib.mjs'

/** 書き漏れの一覧を返す */
export function lint(spec) {
  const ng = []
  // #region rules
  for (const { method, path, op } of operations(spec)) {
    const at = `${method.toUpperCase()} ${path}`
    const codes = Object.keys(op.responses)
    if (!op.operationId) ng.push(`${at}: operationId がない(作られるメソッドの名前が決まらない)`)
    if (!codes.some((c) => c.startsWith('4'))) ng.push(`${at}: 失敗の返事が 1 つも書かれていない`)
    if (method === 'get' && path.split('/').length === 2 && !op.parameters) ng.push(`${at}: 一覧なのに、条件も件数の上限もない`)
    for (const [c, r] of Object.entries(op.responses))
      if (c !== '204' && !resolve(spec, r).content) ng.push(`${at}: ${c} の中身が書かれていない`)
  }
  for (const [name, s] of Object.entries(spec.components?.schemas ?? {})) {
    if (s.type === 'object' && !s.required) ng.push(`${name}: 必ずある項目(required)が書かれていない`)
    for (const [k, raw] of Object.entries(s.properties ?? {})) {
      const p = resolve(spec, raw)
      if (!p.description) ng.push(`${name}.${k}: 説明がない`)
      if (p.type === 'string' && !p.maxLength && !p.pattern && !p.format && !p.enum) ng.push(`${name}.${k}: 文字の長さや形が決まっていない`)
      if (p.type === 'integer' && (p.minimum === undefined || p.maximum === undefined)) ng.push(`${name}.${k}: 数の範囲が決まっていない`)
    }
  }
  // #endregion rules
  for (const ref of new Set(JSON.stringify(spec).match(/#\/components\/[^"]+/g) ?? []))
    if (!resolve(spec, { $ref: ref })) ng.push(`${ref}: 指した先がない`)
  return ng
}

if (process.argv[1]?.endsWith('lint.mjs')) {
  const ng = lint(load(process.argv[2]))
  ng.forEach((s) => console.log('× ' + s))
  console.log(ng.length ? `${ng.length} 件` : '○ 書き漏れなし')
}
