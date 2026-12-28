// はじめに(/roadmap)の図が使う、カリキュラムの一覧。正本は data/roadmap.json と、各 index.md の frontmatter
import roadmap from '../../../../../data/roadmap.json'
import { data as curricula } from '../../curricula.data'

export interface Node { id: string; title: string; kind: string; level: number; goal: string; stage: string; hours: number; needs: string[] }

const meta = Object.fromEntries((curricula as any[]).map(c => [c.roadmapId, c]))
export const stages = roadmap.stages.map(s => ({ key: s.key, order: s.order, title: s.title }))
export const nodes: Node[] = roadmap.stages.flatMap(s => s.nodes.map(n => ({
  id: n.id, title: n.title, kind: n.kind, level: n.level, goal: n.goal, stage: s.key,
  hours: meta[n.id]?.hours ?? 0, needs: meta[n.id]?.prerequisites ?? []
})))
const byId = Object.fromEntries(nodes.map(n => [n.id, n]))
// 名前を間違えたら、ビルドを失敗させる
export function node(id: string): Node {
  if (!byId[id]) throw new Error(`roadmap.json にないカリキュラム: ${id}`)
  return byId[id]
}
// 先に終えておくもの(その前提も、すべてたどる)
export function allNeeds(id: string, found = new Set<string>()): Set<string> {
  for (const p of node(id).needs) if (!found.has(p)) { found.add(p); allNeeds(p, found) }
  return found
}
export const LEVELS = [{ v: 1, t: '新人' }, { v: 2, t: '若手' }, { v: 3, t: '中堅' }]
export const KIND: Record<string, string> = { must: '必須', rec: '推奨', opt: '選択', legacy: '保守で必要' }
