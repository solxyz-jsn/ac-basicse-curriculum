// カリキュラムの機械検査。CI で実行し、1 件でもエラーがあれば失敗させる。
// ルールの意図は AGENTS.md の「検査ルール」を参照。
import fs from 'node:fs'
import path from 'node:path'
import matter from 'gray-matter'
import { DOCS, nodes, byId, STATUSES, CURRICULUM_SECTIONS, LESSON_SECTIONS, THUMBNAIL_DIR, PAGE_THUMBNAILS } from './lib.mjs'

const errors = []
const warns = []
const err = (f, m) => errors.push(`${path.relative(DOCS, f)}: ${m}`)
const rank = s => STATUSES.indexOf(s)
const headings = body => [...body.matchAll(/^##\s+(.+)$/gm)].map(m => m[1].trim())
const hasTodo = body => /TODO/.test(body.replace(/<!--[\s\S]*?-->/g, ''))
const stripComments = body => body.replace(/<!--[\s\S]*?-->/g, '')
// 「## 見出し」から次の「## 」までの本文(HTML コメントは除く)
const section = (body, name) => {
  const m = stripComments(body).match(new RegExp(`^##\\s+${name}\\s*$([\\s\\S]*?)(?=^##\\s|(?![\\s\\S]))`, 'm'))
  return m ? m[1] : ''
}
// <<< で取り込むファイル(コメント外)。#region と {行番号} を除いたパス
const imports = body => [...stripComments(body).matchAll(/^<<<\s+(\S+)/gm)].map(m => m[1].replace(/[#{].*$/, ''))

const needs = {}
for (const n of nodes) {
  const dir = path.join(DOCS, n.id)
  const idx = path.join(dir, 'index.md')
  if (!fs.existsSync(idx)) { warns.push(`${n.id}: カリキュラム未作成(npm run seed -- ${n.id})`); continue }
  const { data: fm, content } = matter.read(idx)

  if (fm.roadmapId !== n.id) err(idx, `roadmapId が ${n.id} ではない`)
  if (!STATUSES.includes(fm.status)) err(idx, `status が不正: ${fm.status}`)
  if (fm.kind !== n.kind) err(idx, `kind が roadmap.json(${n.kind})と不一致`)
  if (fm.level !== n.level) err(idx, `level が roadmap.json(${n.level})と不一致`)
  for (const p of fm.prerequisites ?? []) if (!byId[p]) err(idx, `prerequisites に存在しない roadmapId: ${p}`)
  for (const p of fm.prerequisites ?? []) if (byId[p]) {
    if (byId[p].level > n.level) err(idx, `prerequisites の ${p} は、より後の段階(level ${byId[p].level})`)
    if (n.kind === 'must' && byId[p].kind !== 'must') err(idx, `必須のカリキュラムが、必須ではない ${p} を前提にしている`)
  }
  needs[n.id] = fm.prerequisites ?? []
  const hs = headings(content)
  for (const s of CURRICULUM_SECTIONS) if (!hs.includes(s)) err(idx, `見出し「## ${s}」がない`)

  const lessons = fs.readdirSync(dir).filter(f => /^\d{2}\.md$/.test(f)).sort()
  if (!lessons.length) err(idx, 'レッスンが 1 つもない')
  for (const f of lessons) if (!content.includes(`](./${f.replace('.md', '')})`)) err(idx, `レッスン一覧に ./${f.replace('.md', '')} へのリンクがない`)

  let minLesson = Infinity
  for (const f of lessons) {
    const file = path.join(dir, f)
    const { data: l, content: body } = matter.read(file)
    if (l.curriculum !== n.id) err(file, `curriculum が ${n.id} ではない`)
    if (l.order !== +f.slice(0, 2)) err(file, `order(${l.order})がファイル名と不一致`)
    if (!l.title) err(file, 'title がない')
    if (!STATUSES.includes(l.status)) { err(file, `status が不正: ${l.status}`); continue }
    minLesson = Math.min(minLesson, rank(l.status))
    const lh = headings(body)
    for (const s of LESSON_SECTIONS) if (!lh.includes(s)) err(file, `見出し「## ${s}」がない`)
    if (!body.includes('<Quiz />')) err(file, '<Quiz /> がない')
    for (const imp of imports(body)) {
      const target = imp.startsWith('@/') ? path.join(DOCS, imp.slice(2)) : path.resolve(dir, imp)
      if (!fs.existsSync(target)) err(file, `取り込むファイルがない: ${imp}`)
    }

    const quiz = l.quiz ?? []
    quiz.forEach((q, i) => {
      if (!q.q || !Array.isArray(q.choices) || q.choices.length < 2) err(file, `quiz[${i}] の q / choices が不正`)
      else if (!Number.isInteger(q.answer) || q.answer < 0 || q.answer >= q.choices.length) err(file, `quiz[${i}] の answer が choices の範囲外`)
      if (rank(l.status) >= rank('review') && !q.explain) err(file, `quiz[${i}] に explain がない`)
    })
    if (rank(l.status) >= rank('review')) {
      if (hasTodo(body)) err(file, 'TODO が残っている')
      if (typeof l.minutes !== 'number') err(file, 'minutes が未設定')
      if (quiz.length < 3) err(file, '確認問題が 3 問未満')
      if (n.stage === 'java' && !/```java/.test(section(body, 'コード例')) && !imports(section(body, 'コード例')).some(f => f.endsWith('.java')))
        err(file, 'コード例に Java のコード(```java または <<< で .java を取り込む)がない')
      if (!/<Figure[\s>]/.test(section(body, '全体像'))) err(file, '「全体像」に <Figure> の図がない')
      if (!/<Try[\s>]/.test(section(body, '手を動かす'))) err(file, '「手を動かす」に <Try> がない')
      if (!/<Compare[\s>]/.test(section(body, 'よくある間違い'))) err(file, '「よくある間違い」に <Compare> がない')
    }
  }

  if (rank(fm.status) >= rank('review')) {
    if (hasTodo(content)) err(idx, 'TODO が残っている')
    if (typeof fm.hours !== 'number') err(idx, 'hours が未設定')
    if (!fm.owner) err(idx, 'owner が未設定')
  }
  if (rank(fm.status) >= rank('review') && rank(fm.status) > minLesson) err(idx, `status(${fm.status})がレッスンの最低 status(${STATUSES[minLesson]})より進んでいる`)
}

// 前提が輪になっていると、どこからも始められない
const seen = new Set()
const walk = (id, trail) => {
  if (trail.includes(id)) { errors.push(`prerequisites が循環している: ${[...trail.slice(trail.indexOf(id)), id].join(' → ')}`); return }
  if (seen.has(id)) return
  for (const p of needs[id] ?? []) walk(p, [...trail, id])
  seen.add(id)
}
for (const n of nodes) walk(n.id, [])

const dirs = fs.readdirSync(DOCS, { withFileTypes: true }).filter(d => d.isDirectory() && !d.name.startsWith('.') && d.name !== 'public')
for (const d of dirs) if (!byId[d.name]) errors.push(`${d.name}/: roadmap.json に存在しないディレクトリ`)

// Academy に登録するサムネイル
for (const id of [...nodes.map(n => n.id), ...PAGE_THUMBNAILS]) {
  const f = path.join(THUMBNAIL_DIR, `${id}.png`)
  if (!fs.existsSync(f)) err(f, `サムネイルがない(npm run thumbnails -- ${id})`)
}

const tally = Object.fromEntries(STATUSES.map(s => [s, 0]))
for (const n of nodes) { const f = path.join(DOCS, n.id, 'index.md'); if (fs.existsSync(f)) tally[matter.read(f).data.status]++ }
console.log('status:', STATUSES.map(s => `${s} ${tally[s]}`).join(' / '))
warns.forEach(w => console.log('warn  ' + w))
errors.forEach(e => console.log('error ' + e))
if (errors.length) { console.log(`\n${errors.length} 件のエラー`); process.exit(1) }
console.log('OK')
