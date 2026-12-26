<script setup lang="ts">
// req/04 全体像:samples/req/04 の scope.csv、changes.csv、Main.java(使える人日 80)
import { computed, ref } from 'vue'

const CAP = 80
const must = 12 + 10 + 9 + 14 + 8
const steps = [0, 5, 6, 7]
const labels = ['合意したとき', 'C-01 まで', 'C-03 まで', 'C-05 まで']
const n = ref(3)
const changes = computed(() => steps[n.value])
const graph = computed(() => must + 16 + changes.value + 9 <= CAP)
const parts = computed(() => {
  const list = [
    { t: '必須 53', d: must, c: 'accent' },
    { t: '重要 16', d: 16, c: '' },
    ...(changes.value ? [{ t: String(changes.value), d: changes.value, c: 'bad' }] : []),
    ...(graph.value ? [{ t: 'グラフ 9', d: 9, c: 'good' }] : [])
  ]
  let at = 0
  return list.map((p) => { const r = { ...p, at }; at += p.d; return r })
})
const used = computed(() => parts.value.reduce((a, p) => a + p.d, 0))
const s = 7.6
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>受けた変更</span>
      <div class="fx-seg" role="radiogroup" aria-label="どこまで変更を受けたか">
        <button v-for="(l, i) in labels" :key="l" role="radio" :aria-checked="n === i" @click="n = i">{{ l }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 132" role="img" aria-label="80 人日の箱に入る作業の内訳">
      <text class="t-sub" x="16" y="14">使える人日 80</text>
      <rect class="line dash" x="16" y="26" :width="CAP * s" height="52" rx="4" style="fill: none" />
      <g v-for="p in parts" :key="p.t + p.at">
        <rect class="box" :class="p.c" :x="16 + p.at * s" y="26" :width="p.d * s" height="52" rx="4" />
        <text class="t-mid" :x="16 + (p.at + p.d / 2) * s" y="52">{{ p.t }}</text>
      </g>
      <text class="t-strong" :class="graph ? 't-good' : 't-bad'" x="16" y="102">{{ graph ? '全部入る' : '集計グラフ(9 人日)が入らない' }}。残り {{ CAP - used }} 人日</text>
    </svg>
    <p class="fx-note">{{ changes === 0 ? '合意した日には、全部が入っていた。余りは 2 人日。' : '変更(赤)は、合計しても ' + changes + ' 人日。それでも、約束していた集計グラフが押し出された。受けるたびに「代わりに何をやめるか」を決めていないと、最後の月に気づく。' }}</p>
  </div>
</template>
