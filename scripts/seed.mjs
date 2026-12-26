// ロードマップ(data/roadmap.json)から、カリキュラムとレッスンの種を生成する。
// 既存ファイルは上書きしない。  使い方: npm run seed [-- <roadmapId> ...] [-- --force]
import path from 'node:path'
import { DOCS, nodes, byId, curriculumIndex, lesson, write } from './lib.mjs'

const args = process.argv.slice(2)
const force = args.includes('--force')
const ids = args.filter(a => !a.startsWith('--'))
const targets = ids.length ? ids.map(id => byId[id] ?? (() => { throw new Error(`unknown roadmapId: ${id}`) })()) : nodes

let made = 0
for (const n of targets) {
  if (write(path.join(DOCS, n.id, 'index.md'), curriculumIndex(n), force)) made++
  n.topics.forEach((t, i) => {
    const nn = String(i + 1).padStart(2, '0')
    if (write(path.join(DOCS, n.id, `${nn}.md`), lesson(n.id, i + 1, t), force)) made++
  })
}
console.log(`${targets.length} カリキュラム / ${made} ファイルを生成`)
