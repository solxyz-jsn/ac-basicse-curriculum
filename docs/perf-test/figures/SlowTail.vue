<script setup lang="ts">
// perf-test/01 全体像:samples/perf-test/01 の App.java(10 回に 1 回が 600 ミリ秒、20 回に 1 回は中身がエラー)と run.out
import { computed, ref } from 'vue'

const views = [
  { b: '平均を見る', t: '平均 約 110 ミリ秒 → 目標 300 ミリ秒の中', c: 't-good', n: '遅い 1 割が、速い 9 割に薄められている。これだけで合格にすると、10 回に 1 回待たされる利用者の声と合わない。' },
  { b: '95% を見る', t: '95% は 約 600 ミリ秒以内 → 目標 300 ミリ秒を超えた', c: 't-bad', n: '遅い 1 割が見えた。目標は「平均」ではなく「95% が何秒以内」で決める。' },
  { b: '中身も見る', t: '200 が返ったのに、中身がエラー 10 回(5%)', c: 't-bad', n: '返事の番号は全部 200。中身を確かめていないと、エラーの画面を速く返しているだけでも「速い」になる。' }
]
const n = ref(0)
const v = computed(() => views[n.value])
const cells = Array.from({ length: 200 }, (_, i) => ({ slow: (i + 1) % 10 === 0, bad: (i + 1) % 20 === 0 }))
const cls = (c: { slow: boolean; bad: boolean }) => (n.value === 2 ? (c.bad ? 'bad' : 'good') : n.value === 1 ? (c.slow ? 'bad' : 'good') : 'good')
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>結果の見方</span>
      <div class="fx-seg" role="radiogroup" aria-label="結果の見方">
        <button v-for="(k, i) in views" :key="k.b" role="radio" :aria-checked="n === i" @click="n = i">{{ k.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 168" role="img" aria-label="200 回の要求の結果を、1 回 1 つの棒で並べたもの">
      <rect v-for="(c, i) in cells" :key="i" class="box" :class="cls(c)" :x="20 + i * 3.2" :y="c.slow ? 16 : 100" width="2.6" :height="c.slow ? 92 : 8" style="stroke-width: 0.5" />
      <line class="line dash" x1="16" x2="664" y1="62" y2="62" />
      <text class="t-sub halo t-end" x="664" y="52">目標 300 ミリ秒</text>
      <text class="t-sub" x="20" y="124">200 回の要求。棒の高さは応答時間</text>
      <text class="t-strong" :class="v.c" x="20" y="152">{{ v.t }}</text>
    </svg>
    <p class="fx-note">{{ v.n }}</p>
  </div>
</template>
