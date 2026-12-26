<script setup lang="ts">
// java-basic/05:前回の結果に plusMonths(1) を足し続けると、本来の日(31 日なら月末)からずれていく
import { computed, ref } from 'vue'

const year = 2025
const len = (y: number, m: number) => new Date(y, m, 0).getDate()   // m は 1〜12
const startDay = ref(31)
const months = [1, 2, 3, 4, 5, 6]
const rows = computed(() => {
  let d = startDay.value
  return months.map((m, i) => {
    if (i > 0) d = Math.min(d, len(year, m))      // plusMonths は、その月にない日を月末に丸める
    return { m, days: len(year, m), chain: d, end: Math.min(startDay.value, len(year, m)) }
  })
})
const x = (day: number) => 110 + (day - 1) * 12.5
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>実行日</span>
      <div class="fx-seg" role="radiogroup" aria-label="実行日">
        <button v-for="d in [31, 30, 29]" :key="d" role="radio" :aria-checked="startDay === d" @click="startDay = d">毎月 {{ d }} 日{{ d === 31 ? '(月末)' : '' }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 300" role="img" aria-label="1 月から 6 月の各月で、plusMonths を繰り返した日付と、その月の正しい日の位置">
      <g v-for="(r, i) in rows" :key="r.m">
        <text class="t-strong" x="20" :y="30 + i * 44">{{ r.m }} 月</text>
        <rect class="box" x="110" :y="20 + i * 44" :width="(r.days - 1) * 12.5 + 4" height="20" rx="4" />
        <circle :cx="x(r.end) + 2" :cy="30 + i * 44" r="7" class="box good" />
        <circle :cx="x(r.chain) + 2" :cy="30 + i * 44" r="4.5" class="box bad" />
        <text class="t-sub" :x="x(31) + 20" :y="30 + i * 44">{{ r.chain === r.end ? `${r.m}/${r.chain}` : `${r.m}/${r.chain}(正しくは ${r.end} 日)` }}</text>
      </g>
      <circle cx="120" cy="282" r="4.5" class="box bad" />
      <text class="t-sub" x="132" y="282">前回 + plusMonths(1)</text>
      <circle cx="320" cy="282" r="7" class="box good" />
      <text class="t-sub" x="334" y="282">YearMonth から毎回求めた日</text>
    </svg>
    <p class="fx-note">
      2 月で一度 28 日に丸められると、3 月以降は 28 日のまま戻らない。
      赤い点(前回の結果に足した日)は、緑(その月の正しい日)から離れたまま進む。
    </p>
  </div>
</template>
