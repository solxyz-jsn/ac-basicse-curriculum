// 仕様書(OpenAPI)の schemas から、型を作る。openapi-generator などの役目をまねる小さな道具
//   node types.mjs 仕様書.yaml
import { load } from '../../openapi/api/lib.mjs'

const spec = load(process.argv[2])
const type = (s) =>
  s.$ref ? s.$ref.split('/').pop()
    : s.enum ? s.enum.map((v) => `'${v}'`).join(' | ')
    : s.type === 'array' ? `${type(s.items)}[]`
    : s.type === 'integer' ? 'number' : s.type
console.log('// 仕様書から作った。手で直さない')
for (const [name, s] of Object.entries(spec.components.schemas)) {
  if (s.type !== 'object') { console.log(`export type ${name} = ${type(s)}`); continue }
  console.log(`export type ${name} = {`)
  for (const [k, p] of Object.entries(s.properties)) {
    console.log(`  /** ${p.description ?? ''} */`.replace('/**  */', '').trimEnd() || '')
    console.log(`  ${k}${s.required.includes(k) ? '' : '?'}: ${type(p)}`)
  }
  console.log('}')
}
