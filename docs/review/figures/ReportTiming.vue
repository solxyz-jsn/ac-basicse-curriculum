<script setup lang="ts">
// review/03 全体像:遅れに気づいてから伝えるまでの日数と、残っている手(10 日の作業で、4 日目に気づいた例)
import { computed, ref } from 'vue'

const points = [
  { b: '気づいた日', d: 4, n: '期限まで 6 日ある。影響を受ける人も、予定を組み直せる。遅れは「相談」で済む。' },
  { b: '3 日後', d: 7, n: '人を足しても、仕事を覚えるころには期限が来る。動かせるのは、順番と範囲だけ。' },
  { b: '前日', d: 9, n: '顧客に、期限の相談をするしかない。「いつから分かっていたのか」と聞かれる。' },
  { b: '期限の日', d: 10, n: '打てる手がない。次の人は、すでに準備をして待っている。' }
]
const options = [
  { t: '別の人に一部を渡す', until: 5 }, { t: '作業の順番を替える', until: 7 }, { t: '作る範囲を相談する', until: 8 }, { t: '期限を相談する', until: 9 }
]
const n = ref(0)
const p = computed(() => points[n.value])
const X = (d: number) => 40 + (d - 1) * 66
const left = computed(() => options.filter(o => p.value.d <= o.until).length)
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>伝える日</span>
      <div class="fx-seg" role="radiogroup" aria-label="遅れを伝える日">
        <button v-for="(x, i) in points" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 206" role="img" aria-label="10 日の作業の中で、遅れに気づいた日と伝える日、残っている手">
      <line class="line" x1="40" x2="634" y1="50" y2="50" />
      <line v-if="p.d > 4" class="line bad" :x1="X(4)" :x2="X(p.d)" y1="50" y2="50" stroke-width="5" />
      <g v-for="d in 10" :key="d">
        <circle class="box" :class="d === p.d ? 'accent' : ''" :cx="X(d)" cy="50" :r="d === p.d ? 10 : 5" />
        <text class="t-sub t-mid" :x="X(d)" y="76">{{ d }} 日目</text>
      </g>
      <text class="t-sub t-mid" :x="X(4)" y="22">気づく</text>
      <text v-if="p.d > 4" class="t-strong t-accent t-mid" :x="X(p.d) - (p.d === 10 ? 10 : 0)" y="22">伝える</text>
      <text v-if="p.d < 10" class="t-sub t-end" x="660" y="22">期限</text>
      <text class="t-strong" x="20" y="108">残っている手: {{ left }}</text>
      <g v-for="(o, i) in options" :key="o.t">
        <rect class="box" :class="p.d <= o.until ? 'good' : ''" :opacity="p.d <= o.until ? 1 : 0.35" :x="20 + (i % 2) * 324" :y="122 + Math.floor(i / 2) * 42" width="316" height="34" rx="5" />
        <text :opacity="p.d <= o.until ? 1 : 0.45" :class="p.d <= o.until ? 't-good' : 't-sub'" :x="36 + (i % 2) * 324" :y="139 + Math.floor(i / 2) * 42">{{ p.d <= o.until ? '○' : '×' }} {{ o.t }}</text>
      </g>
    </svg>
    <p class="fx-note">{{ p.n }}</p>
  </div>
</template>
