<script setup lang="ts">
// report/03 全体像:欄の見た目と中身。読んだ結果は samples/report/03/run.out
import { computed, ref } from 'vue'

const cases = [
  { b: '商品コード', typed: '00123', see: '123', has: '数 123', got: '123.0', cls: 'bad', n: '打ったとたんに、0 が消えた。ファイルの中にも、もう残っていない。' },
  { b: '金額', typed: '12000', see: '12,000', has: '数 12000 + 見せ方 #,##0', got: '12000.0', cls: 'accent', n: 'カンマは見せ方で、中身にはない。toString() で読むと、なかったはずの .0 が付く。' },
  { b: '日付', typed: '2026/12/1', see: '2026/12/1', has: '数 46357 + 見せ方 yyyy/m/d', got: '2026/12/1(見せ方のとおりの文字)', cls: 'accent', n: '日付という種類はない。1900 年からの日数が入っている。見せ方を消すと、46357 と見える。' },
  { b: '式', typed: '=B1*2', see: '24,000', has: '式 B1*2 と、最後に計算した値', got: 'B1*2', cls: 'bad', n: 'プログラムが作ったファイルでは、最後に計算した値が 0 のことがある。Excel で一度開くと、計算される。' }
]
const n = ref(0)
const c = computed(() => cases[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>欄</span>
      <div class="fx-seg" role="radiogroup" aria-label="欄">
        <button v-for="(x, i) in cases" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 176" role="img" :aria-label="`打ったもの ${c.typed}、見えるもの ${c.see}、入っているもの ${c.has}`">
      <g v-for="(r, i) in [['利用者が打った', c.typed, ''], ['画面に見える', c.see, ''], ['ファイルに入っている', c.has, 'accent'], ['toString() で読んだ', c.got, c.cls]]" :key="r[0]">
        <rect class="box" :class="r[2]" x="190" :y="6 + i * 43" width="478" height="34" rx="4" />
        <text class="t-strong" x="12" :y="23 + i * 43">{{ r[0] }}</text>
        <text class="t-mono" :class="r[2] ? 't-' + r[2] : ''" x="206" :y="23 + i * 43">{{ r[1] }}</text>
      </g>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
