import fs from 'node:fs'
import path from 'node:path'
import { fileURLToPath } from 'node:url'

export const ROOT = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..')
export const DOCS = path.join(ROOT, 'docs')
export const roadmap = JSON.parse(fs.readFileSync(path.join(ROOT, 'data/roadmap.json'), 'utf8'))
export const nodes = roadmap.stages.flatMap(s => s.nodes.map(n => ({ ...n, stage: s.key })))
export const byId = Object.fromEntries(nodes.map(n => [n.id, n]))
export const STATUSES = ['seed', 'draft', 'review', 'published']
export const CURRICULUM_SECTIONS = ['このカリキュラムの位置づけ', '到達目標', '前提知識', 'レッスン', '総合演習', '参考教材']
export const LESSON_SECTIONS = ['このレッスンのゴール', '全体像', '解説', 'コード例', '手を動かす', 'よくある間違い', '現場では', '確認問題']
// Academy に登録するサムネイル(scripts/thumbnails.mjs)。カリキュラムごとと、ここに挙げたページの分を作る
export const THUMBNAIL_DIR = path.join(DOCS, 'public', 'thumbnails')
export const PAGE_THUMBNAILS = ['roadmap', 'setup']

const y = s => JSON.stringify(s) // YAML として安全な文字列

export function curriculumIndex(n) {
  return `---
roadmapId: ${n.id}
title: ${y(n.title)}
stage: ${n.stage}
kind: ${n.kind}
level: ${n.level}
status: seed
hours: null
owner: ""
prerequisites: []
---

# ${n.title}

## このカリキュラムの位置づけ

${n.context}

## 到達目標

${n.goal}

<!-- TODO: 到達目標を「〜できる」で終わる観察可能な行動 2〜4 個に分解する -->

## 前提知識

- TODO: 先に終えておくカリキュラム(frontmatter の prerequisites にも roadmapId で書く)

## レッスン

${n.topics.map((t, i) => `${i + 1}. [${t}](./${String(i + 1).padStart(2, '0')})`).join('\n')}

## 総合演習

TODO: 現場の業務を模した課題を 1 つ。入力・期待する成果物・採点観点を書く。

## 参考教材

${n.resources.map(r => `- ${r}`).join('\n')}
`
}

export function lesson(id, order, title) {
  return `---
title: ${y(title)}
curriculum: ${id}
order: ${order}
status: seed
minutes: null
quiz: []
---

# ${title}

## このレッスンのゴール

TODO: このレッスンを終えたら何ができるようになるか(「〜できる」で 1〜3 行)

## 全体像

TODO: 仕組みを 1 枚で見せる図と、その前後に 2〜3 文。図は docs/${id}/figures/ に Vue 部品として作り、Figure で囲む(書き方は AGENTS.md「図」、見本は docs/test/02.md)

## 解説

TODO: 表は 2 つまで。仕組みが分かりにくいところには図を足す

## コード例

TODO: samples/${id}/ に置いた動くコードを <<< で取り込む。Java は Java 21 以降の構文で書く

## 手を動かす

TODO: Try の中に、サンプルを動かし、書き換えて結果が変わることを確かめる手順を番号付きで書く。手順の結果は実際に試して書く

## よくある間違い

TODO: レビューで実際に指摘される例を、Compare で悪い例と良い例を並べて 2〜3 個

## 現場では

TODO: SIer の案件でこの知識がどう効くか(障害事例、設計書での扱い、レビュー観点)

## 確認問題

<Quiz />
`
}

export const write = (file, body, force) => {
  if (fs.existsSync(file) && !force) return false
  fs.mkdirSync(path.dirname(file), { recursive: true })
  fs.writeFileSync(file, body)
  return true
}
