<script setup lang="ts">
// db-perf/04 全体像:samples/db-perf/04/top.out
import { computed, ref } from 'vue'

const total = ref(true)
const sqls = [
  { s: '明細の件数(受注一覧から 1 行ごと)', calls: 1000, one: 4, sum: 4000 },
  { s: '月の売上', calls: 2, one: 1870, sum: 3740 },
  { s: '得意先の名前(受注一覧から 1 行ごと)', calls: 1000, one: 3, sum: 3000 },
  { s: '得意先の受注', calls: 1, one: 42, sum: 42 }
]
const rows = computed(() => [...sqls].sort((a, b) => total.value ? b.sum - a.sum : b.one - a.one))
const w = (r: typeof sqls[number]) => Math.max(3, total.value ? r.sum * 0.065 : r.one * 0.139)
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>並べる基準</span>
      <div class="fx-seg" role="radiogroup" aria-label="SQL を並べる基準">
        <button role="radio" :aria-checked="!total" @click="total = false">1 回の重さ</button>
        <button role="radio" :aria-checked="total" @click="total = true">合計の重さ</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 208" role="img" aria-label="4 つの SQL を、読んだブロックの多い順に並べた棒グラフ">
      <g v-for="(r, i) in rows" :key="r.s">
        <text x="16" :y="16 + i * 50">{{ r.s }}</text>
        <text class="t-sub t-end" x="664" :y="16 + i * 50">{{ r.calls.toLocaleString('en-US') }} 回 × {{ r.one.toLocaleString('en-US') }}</text>
        <rect class="box" :class="r.calls === 1000 ? 'bad' : 'accent'" x="16" :y="26 + i * 50" :width="w(r)" height="20" rx="3" />
        <text class="t-strong" :x="24 + w(r)" :y="36 + i * 50">{{ (total ? r.sum : r.one).toLocaleString('en-US') }}</text>
      </g>
    </svg>
    <p class="fx-note">{{ total ? '受注一覧の 2 つを足すと 7,000 ブロック。1 画面を 1 回開いただけで、月の売上 2 回分を超える。通信の往復も 2,000 回ある。' : '1 回ずつで見ると、受注一覧の SQL は速くて問題がないように見える。「遅い SQL」だけを探すと、見落とす。' }}</p>
  </div>
</template>
