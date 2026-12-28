import fs from 'node:fs'
import path from 'node:path'
import { createContentLoader } from 'vitepress'

// そのカリキュラムのサンプルを動かすのに要る道具。手で書くと漏れるので、samples/ の中身から決める
const SAMPLES = path.resolve(process.cwd(), 'samples')
const SKIP = new Set(['node_modules', 'target', 'work', 'dist', 'build', '.gradle'])
function files(dir: string): string[] {
  if (!fs.existsSync(dir)) return []
  return fs.readdirSync(dir, { withFileTypes: true }).flatMap(e =>
    e.isDirectory() ? (SKIP.has(e.name) ? [] : files(path.join(dir, e.name))) : [path.join(dir, e.name)])
}
function toolsOf(id: string): string[] {
  const all = files(path.join(SAMPLES, id))
  const has = (name: RegExp, body?: RegExp) => all.some(f => name.test(path.basename(f)) && (!body || body.test(fs.readFileSync(f, 'utf8'))))
  const tools: string[] = []
  if (has(/\.java$/)) tools.push('JDK 25')
  if (has(/^pom\.xml$/)) tools.push('Maven')
  if (has(/\.mjs$/) || has(/\.sh$/, /(^|[\s|;(])node\s/m)) tools.push('Node.js')
  // db-lab は、練習用の DB を Docker で動かす共通の道具
  if (has(/\.sh$/, /\bdocker\b|db-lab/) || has(/\.steps$/) || has(/^compose\.yaml$/) || has(/^pom\.xml$/, /testcontainers/)) tools.push('Docker')
  if (has(/\.mjs$/, /withPage/)) tools.push('Chrome')
  return tools
}

// 一覧ページ用:各カリキュラムの index.md の frontmatter を集める
export default createContentLoader('*/index.md', {
  transform: raw => raw.map(p => ({ url: p.url, tools: toolsOf(p.frontmatter.roadmapId), ...p.frontmatter }))
})
