<script setup lang="ts">
// monitor/05 全体像:samples/monitor/05/timeline.csv と expected.txt
import { computed, ref } from 'vue'

const cases = [
  { b: '実際', parts: [['気づくまで', 25], ['動き出すまで', 15], ['調べる', 25], ['直す', 10]], c: 'bad', n: '75 分のうち、直す作業は 10 分だけ。半分以上は、気づくまでと、動き出すまでの時間だった。' },
  { b: '早く調べられたら', parts: [['気づくまで', 25], ['動き出すまで', 15], ['調べる', 5], ['直す', 10]], c: 'accent', n: '調査の手順書を整えると、20 分縮む(見積もり)。' },
  { b: 'バッチの遅れを監視していたら', parts: [], c: 'good', n: '朝 7:00 に気づければ、直すのに 50 分かかっても、9:00 の業務開始に間に合う。影響は 0 分になる(見積もり)。いちばん効くのは、直す速さではなく、気づく早さだった。' }
]
const n = ref(0)
const c = computed(() => cases[n.value])
const bars = computed(() => { let at = 0; return c.value.parts.map(([t, m]) => { const b = { t, m: m as number, at }; at += m as number; return b }) })
const total = computed(() => bars.value.reduce((a, b) => a + b.m, 0))
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>もし</span>
      <div class="fx-seg" role="radiogroup" aria-label="改善した場合">
        <button v-for="(k, i) in cases" :key="k.b" role="radio" :aria-checked="n === i" @click="n = i">{{ k.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 132" role="img" aria-label="影響が出てから復旧するまでの時間の内訳">
      <text class="t-sub" x="16" y="14">9:00 業務開始</text>
      <g v-for="(b, i) in bars" :key="i">
        <rect class="box" :class="i < 2 ? 'bad' : i === 2 ? 'accent' : 'good'" :x="16 + b.at * 8.6" y="28" :width="b.m * 8.6" height="50" rx="4" />
        <text class="t-mid" :class="b.m < 10 ? 't-sub' : ''" :x="16 + (b.at + b.m / 2) * 8.6" y="45">{{ b.t }}</text>
        <text class="t-sub t-mid" :x="16 + (b.at + b.m / 2) * 8.6" y="65">{{ b.m }} 分</text>
      </g>
      <text v-if="!bars.length" class="t-strong t-good" x="16" y="53">7:00 に検知 → 7:50 に対処 → 業務への影響なし</text>
      <text class="t-strong" :class="'t-' + c.c" x="16" y="110">業務に影響した時間 {{ total }} 分</text>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
