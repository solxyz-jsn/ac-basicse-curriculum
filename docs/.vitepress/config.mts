import { defineConfig } from 'vitepress'
import fs from 'node:fs'
import path from 'node:path'
import matter from 'gray-matter'

const docs = path.resolve(__dirname, '..')
const roadmap = JSON.parse(fs.readFileSync(path.resolve(docs, '../data/roadmap.json'), 'utf8'))

// カリキュラムごとのサイドバー(/<id>/ 配下だけに出す)
function lessonsOf(id: string) {
  const dir = path.join(docs, id)
  if (!fs.existsSync(dir)) return []
  return fs.readdirSync(dir)
    .filter(f => /^\d{2}\.md$/.test(f))
    .map(f => ({ f, fm: matter.read(path.join(dir, f)).data }))
    .sort((a, b) => (a.fm.order ?? 0) - (b.fm.order ?? 0))
    .map(({ f, fm }) => ({ text: `${String(fm.order).padStart(2, '0')}. ${fm.title}`, link: `/${id}/${f.replace('.md', '')}` }))
}

const sidebar: Record<string, any[]> = {}
for (const st of roadmap.stages) for (const n of st.nodes) {
  sidebar[`/${n.id}/`] = [
    { text: n.title, items: [{ text: '概要', link: `/${n.id}/` }, ...lessonsOf(n.id)] },
    { text: '← カリキュラム一覧', link: '/' }
  ]
}

// VitePress は、直接開いたページの JS から、固定の HTML(値を差し込まない部品が続くところ)を取り除く。
// v-if で最初は隠れている図の部品まで空になり、ボタンを押すと中身が消える。図(.vue)だけ、まとめる対象から外す
const keepStaticInFigures = (_node: unknown, ctx: any) => {
  if (ctx.filename.endsWith('.vue')) ctx.transformHoist = null
}

export default defineConfig({
  vue: { template: { compilerOptions: { nodeTransforms: [keepStaticInFigures] } } },
  lang: 'ja',
  title: 'SIer Java カリキュラム',
  description: 'SIer Javaフルスタック ロードマップの各項目に対応した学習カリキュラム',
  base: process.env.BASE || '/',
  cleanUrls: true,
  lastUpdated: true,
  head: [['meta', { name: 'robots', content: 'noindex' }]],
  markdown: { lineNumbers: true },
  themeConfig: {
    nav: [{ text: 'はじめに', link: '/roadmap' }, { text: '環境の準備', link: '/setup' }, { text: '一覧', link: '/' }],
    sidebar,
    outline: { level: [2, 3], label: 'このページの内容' },
    docFooter: { prev: '前へ', next: '次へ' },
    lastUpdated: { text: '最終更新' },
    search: { provider: 'local' }
  }
})
