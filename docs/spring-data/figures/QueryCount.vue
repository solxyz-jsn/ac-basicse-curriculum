<script setup lang="ts">
// spring-data/04 全体像:一覧の件数と SQL の回数。4 件は samples/spring-data/04/run.out の MyBatis の例。ほかは 1 + N、1 + 切り上げ(N / 100)、1 の計算
// 時間は、行き来に 1 回 2 ミリ秒かかるとしたときの計算で、測った値ではない
import { computed, ref } from 'vue'

const sizes = [4, 100, 1000]
const n = ref(2)
const rows = computed(() => {
  const N = sizes[n.value]
  return [
    { t: '1 件ずつ読む', q: 1 + N, c: 'bad' },
    { t: '100 件ずつまとめて読む', q: 1 + Math.ceil(N / 100), c: 'good' },
    { t: 'つないで、1 回で読む', q: 1, c: 'good' }
  ]
})
const fmt = (v: number) => v.toLocaleString('ja-JP')
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>一覧の件数</span>
      <div class="fx-seg" role="radiogroup" aria-label="一覧の件数">
        <button v-for="(s, i) in sizes" :key="s" role="radio" :aria-checked="n === i" @click="n = i">{{ fmt(s) }} 件</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 182" role="img" aria-label="読み方ごとの、SQL の回数と、行き来にかかる時間の計算">
      <text class="t-sub" x="20" y="12">SQL の回数(棒の長さ)</text>
      <text class="t-sub t-end" x="660" y="12">行き来だけの時間(1 回 2 ミリ秒として)</text>
      <g v-for="(r, i) in rows" :key="r.t">
        <text x="20" :y="38 + i * 50">{{ r.t }}</text>
        <rect class="box" :class="r.c" x="20" :y="48 + i * 50" :width="Math.max(4, r.q / 1001 * 420)" height="20" rx="3" />
        <text class="t-strong" :class="'t-' + r.c" :x="30 + Math.max(4, r.q / 1001 * 420)" :y="58 + i * 50">{{ fmt(r.q) }} 回</text>
        <text class="t-end" :x="660" :y="58 + i * 50">{{ fmt(r.q * 2) }} ミリ秒</text>
      </g>
    </svg>
    <p class="fx-note">{{ n === 0 ? '4 件なら、どれも一瞬で終わる。開発中のデータは、たいていこの大きさなので、気づけない。' : n === 1 ? 'まだ 0.2 秒。「少し遅い」と感じるくらいで、見過ごされやすい。' : '1 件ずつの読み方だけが、件数と一緒に増えていく。ほかの 2 つは、ほとんど変わらない。' }}</p>
  </div>
</template>
