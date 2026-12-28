<script setup lang="ts">
// pm/01 全体像:samples/pm/01/Main.java の計画と、expected.txt の「5 日遅れたら」
import { computed, ref } from 'vue'

const tasks = [
  { id: 'A', n: '要件の確認', d: 5, after: [] as string[] }, { id: 'B', n: '画面の設計', d: 8, after: ['A'] },
  { id: 'C', n: 'DB の設計', d: 5, after: ['A'] }, { id: 'D', n: '画面の製造', d: 10, after: ['B', 'C'] },
  { id: 'E', n: '帳票の製造', d: 6, after: ['C'] }, { id: 'F', n: '結合テスト', d: 8, after: ['D', 'E'] },
  { id: 'G', n: '移行の準備', d: 12, after: ['C'] }, { id: 'H', n: '受け入れ', d: 5, after: ['F', 'G'] }
]
const critical = ['A', 'B', 'D', 'F', 'H']
const cases = [
  { b: '計画どおり', id: '', n: '青い作業は、前の作業が終わるのを待ってつながっている。この列の長さが、全体の長さになる。' },
  { b: '画面の製造', id: 'D', n: '余裕が 0 日なので、遅れた 5 日が、そのまま全体の遅れになる。' },
  { b: 'DB の設計', id: 'C', n: '余裕は 3 日。5 日遅れると、使い切った後の 2 日だけ、全体が延びる。' },
  { b: '帳票の製造', id: 'E', n: '余裕は 7 日。5 日遅れても、全体は延びない。人を回すなら、ここから。' }
]
const n = ref(0)
const c = computed(() => cases[n.value])
const rows = computed(() => {
  const end: Record<string, number> = {}
  return tasks.map((t) => {
    const s = Math.max(0, ...t.after.map((a) => end[a]))
    end[t.id] = s + t.d + (t.id === c.value.id ? 5 : 0)
    return { ...t, s, e: end[t.id] }
  })
})
const total = computed(() => rows.value[7].e)
const x = (day: number) => 120 + day * 12.8
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>5 日遅れた作業</span>
      <div class="fx-seg" role="radiogroup" aria-label="5 日遅れた作業">
        <button v-for="(k, i) in cases" :key="k.b" role="radio" :aria-checked="n === i" @click="n = i">{{ k.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 254" role="img" aria-label="8 つの作業の日程と、全体の終わり">
      <g v-for="(r, i) in rows" :key="r.id">
        <text x="16" :y="20 + i * 25">{{ r.n }}</text>
        <rect class="box" :class="critical.includes(r.id) ? 'accent' : ''" :x="x(r.s)" :y="10 + i * 25" :width="r.d * 12.8" height="20" rx="3" />
        <rect v-if="r.id === c.id" class="box bad" :x="x(r.s + r.d)" :y="10 + i * 25" :width="5 * 12.8" height="20" rx="3" />
      </g>
      <line class="line dash" :x1="x(36)" :x2="x(36)" y1="6" y2="212" />
      <text class="t-sub t-end" :x="x(36) - 6" y="222">計画の終わり 36 日</text>
      <text class="t-strong" :class="total > 36 ? 't-bad' : 't-good'" x="16" y="244">全体 {{ total }} 日{{ total > 36 ? '(' + (total - 36) + ' 日の遅れ)' : '' }}</text>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
