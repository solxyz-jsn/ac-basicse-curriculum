// SBOM(bom.json)を読み、部品の一覧と、どこから来たかを出す
//   node list.mjs bom.json [探す名前]
import { readFileSync } from 'node:fs'

const bom = JSON.parse(readFileSync(process.argv[2], 'utf8'))
const word = process.argv[3]
const root = bom.metadata.component['bom-ref']
const on = new Map(bom.dependencies.map((d) => [d.ref, d.dependsOn ?? []]))
const name = (ref) => bom.components.find((c) => c['bom-ref'] === ref)?.name ?? bom.metadata.component.name

// #region path
/** 自分のアプリから、その部品までの道 */
function path(ref, from = root, seen = [root]) {
  for (const next of on.get(from) ?? []) {
    if (next === ref) return [...seen, next]
    const found = path(ref, next, [...seen, next])
    if (found) return found
  }
  return null
}
// #endregion path

const hits = bom.components.filter((c) => !word || c.name.includes(word)).sort((a, b) => a.name.localeCompare(b.name))
if (word) console.log(`「${word}」を探す: ${hits.length} 件`)
for (const c of hits) {
  const p = path(c['bom-ref'])
  const license = (c.licenses ?? []).map((l) => l.license?.id ?? l.license?.name ?? l.expression).join('、') || '不明'
  console.log(`${c.name} ${c.version}  [${license}]`)
  console.log(`    ${p.length === 2 ? '自分で書いた' : '連れてこられた'}: ${p.map(name).join(' → ')}`)
}
