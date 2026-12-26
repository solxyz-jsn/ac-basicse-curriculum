// カリキュラムにレッスンを 1 つ追加する。  使い方: npm run new:lesson -- <roadmapId> "<タイトル>"
import fs from 'node:fs'
import path from 'node:path'
import { DOCS, byId, lesson, write } from './lib.mjs'

const [id, title] = process.argv.slice(2)
if (!byId[id] || !title) { console.error('使い方: npm run new:lesson -- <roadmapId> "<タイトル>"'); process.exit(1) }
const dir = path.join(DOCS, id)
const next = Math.max(0, ...fs.readdirSync(dir).filter(f => /^\d{2}\.md$/.test(f)).map(f => +f.slice(0, 2))) + 1
const nn = String(next).padStart(2, '0')
write(path.join(dir, `${nn}.md`), lesson(id, next, title))
console.log(`docs/${id}/${nn}.md を作成しました。index.md のレッスン一覧にも追記してください。`)
