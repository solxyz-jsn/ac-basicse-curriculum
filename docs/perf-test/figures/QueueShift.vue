<script setup lang="ts">
// perf-test/03 全体像:samples/perf-test/03/expected.txt(160 人のとき)
import { computed, ref } from 'vue'

const cases = [
  { b: '今の設定', w: [0, 475, 20], r: 100, p: 600, n: '待っているのは DB の接続の前。だから接続を増やせばよい、と考えたくなる。' },
  { b: 'スレッドを 2 倍', w: [0, 475, 20], r: 100, p: 600, n: '何も変わらない。待ちのないところを広げても、流れる量は同じ。' },
  { b: '接続を 2 倍', w: [0, 377, 120], r: 100, p: 600, n: '接続の前の列が、DB の CPU の前に移っただけ。処理できる量も、応答時間も変わらない。本当に足りないのは、DB の CPU だった。' },
  { b: 'SQL を半分の時間に', w: [0, 0, 0], r: 151, p: 60, n: '足りないところで使う時間を減らした。列がなくなり、応答時間は 10 分の 1 になった。' }
]
const n = ref(0)
const c = computed(() => cases[n.value])
const names = ['AP のスレッド', 'DB の接続', 'DB の CPU']
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>変えたところ</span>
      <div class="fx-seg" role="radiogroup" aria-label="変えた設定">
        <button v-for="(k, i) in cases" :key="k.b" role="radio" :aria-checked="n === i" @click="n = i">{{ k.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 178" role="img" aria-label="3 つの場所で、1 回の要求が待った時間">
      <g v-for="(k, i) in names" :key="k">
        <text x="16" :y="28 + i * 40">{{ k }}</text>
        <rect class="box" :class="c.w[i] > 100 ? 'bad' : ''" x="150" :y="14 + i * 40" :width="Math.max(c.w[i] * 0.85, 2)" height="28" rx="3" />
        <text class="t-sub" :x="160 + c.w[i] * 0.85" :y="28 + i * 40">待ち {{ c.w[i] }} ミリ秒</text>
      </g>
      <text class="t-strong" :class="c.p > 100 ? 't-bad' : 't-good'" x="16" y="154">1 秒に {{ c.r }} 回を処理。95% は {{ c.p }} ミリ秒以内</text>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
