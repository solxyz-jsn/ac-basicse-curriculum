// 仕様書(YAML)を読み、値が仕様に合うかを調べる、教材用の小さな部品
import { readFileSync } from 'node:fs'
import yaml from 'js-yaml'

export const load = (file) => yaml.load(readFileSync(file, 'utf8'), { schema: yaml.JSON_SCHEMA })

/** $ref の指す先を返す。ないときは undefined */
export function resolve(spec, node) {
  if (!node?.$ref) return node
  return resolve(spec, node.$ref.slice(2).split('/').reduce((o, k) => o?.[k], spec))
}

/** 操作を { method, path, op } で並べる */
export const operations = (spec) =>
  Object.entries(spec.paths).flatMap(([path, item]) =>
    Object.entries(item).filter(([m]) => ['get', 'post', 'put', 'patch', 'delete'].includes(m)).map(([method, op]) => ({ method, path, op })))

export const schemaOf = (spec, res) => Object.values(resolve(spec, res)?.content ?? {})[0]?.schema

// #region validate
/** 値が、書いた形に合うか。合わない所を、場所と一緒に並べる */
export function validate(spec, schema, value, at = '返事') {
  const s = resolve(spec, schema)
  const type = value === null ? 'null' : Array.isArray(value) ? 'array' : Number.isInteger(value) ? 'integer' : typeof value
  if (s.type && s.type !== type && !(s.type === 'number' && type === 'integer')) return [`${at}: ${s.type} のはずが ${type}(${JSON.stringify(value)})`]
  const ng = []
  if (s.enum && !s.enum.includes(value)) ng.push(`${at}: ${JSON.stringify(value)} は、決めた値にない`)
  if (s.pattern && !new RegExp(s.pattern).test(value)) ng.push(`${at}: ${JSON.stringify(value)} は、形が違う`)
  if (s.format === 'date' && !/^\d{4}-\d{2}-\d{2}$/.test(value)) ng.push(`${at}: ${JSON.stringify(value)} は、日付の形(2026-12-01)ではない`)
  if (s.maxLength < value?.length || s.minLength > value?.length) ng.push(`${at}: 文字数が範囲の外`)
  if (s.minimum > value || s.maximum < value) ng.push(`${at}: ${value} は範囲の外`)
  if (type === 'array') value.forEach((v, i) => ng.push(...validate(spec, s.items, v, `${at}[${i}]`)))
  if (type === 'object') {
    for (const k of s.required ?? []) if (!(k in value)) ng.push(`${at}.${k}: 必ずあるはずの項目がない`)
    for (const [k, v] of Object.entries(value)) {
      if (s.properties?.[k]) ng.push(...validate(spec, s.properties[k], v, `${at}.${k}`))
      else ng.push(`${at}.${k}: 仕様書にない項目`)
    }
  }
  return ng
}
// #endregion validate
