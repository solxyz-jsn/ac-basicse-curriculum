import { createContentLoader } from 'vitepress'
// 一覧ページ用:各カリキュラムの index.md の frontmatter を集める
export default createContentLoader('*/index.md', {
  transform: raw => raw.map(p => ({ url: p.url, ...p.frontmatter }))
})
