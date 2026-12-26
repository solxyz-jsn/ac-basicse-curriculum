<script setup lang="ts">
// js/04 全体像:jQuery のつながった 1 行は、「選んでいるもの」が段ごとに変わっていく
// 数は samples/js/04/check.out の「$( ) が選んでいる数をたどる」
import { computed, ref } from 'vue'

const step = ref(1)
const parts = [`$('#rows')`, `.find('tr')`, `.filter('.late')`, `.children('td:first-child')`]
const rows = [
  { no: 'A001', c: '青葉商事', late: true },
  { no: 'A002', c: '若松工業', late: true },
  { no: 'A003', c: '青葉商事', late: false },
  { no: 'A004', c: '港運輸', late: false }
]
const d = computed(() => [
  { n: 1, note: 'id が rows の部品を 1 つ選ぶ。$( ) は、いつも「選んだものの集まり」を返す。' },
  { n: 4, note: 'その中の tr をすべて選ぶ。ここから先は 4 行が対象になる。' },
  { n: 2, note: 'late の付いた行だけに絞る。' },
  { n: 2, note: '選んでいるものが、行からセルに移る。この後の .hide() や .text() は、この 2 つのセルに働く。' }
][step.value])
const rowOn = (r: { late: boolean }) => step.value === 1 || (step.value === 2 && r.late)
const cellOn = (r: { late: boolean }) => step.value === 3 && r.late
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>どこまで読んだか</span>
      <div class="fx-seg" role="radiogroup" aria-label="どこまで読んだか">
        <button v-for="i in 4" :key="i" role="radio" :aria-checked="step === i - 1" @click="step = i - 1">{{ i }} 段目</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 232" role="img" aria-label="つながったメソッドの各段で、表のどの部品が選ばれているか">
      <g v-for="(p, i) in parts" :key="p">
        <rect class="box" :class="i === step ? 'accent' : ''" :opacity="i > step ? 0.45 : 1" x="20" :y="14 + i * 42" width="250" height="34" rx="5" />
        <text class="t-mono" x="34" :y="31 + i * 42">{{ p }}</text>
      </g>
      <text class="t-strong t-accent" x="20" y="204">選んでいる数: {{ d.n }}</text>
      <rect class="box" :class="step === 0 ? 'accent' : ''" x="320" y="14" width="340" height="204" rx="8" :style="step === 0 ? '' : 'fill: none'" />
      <text class="t-mono" x="334" y="30">tbody#rows</text>
      <g v-for="(r, i) in rows" :key="r.no">
        <rect class="box" :class="rowOn(r) ? 'accent' : ''" x="334" :y="44 + i * 42" width="312" height="34" rx="4" :style="rowOn(r) ? '' : 'fill: none'" />
        <rect v-if="cellOn(r)" class="box accent" x="338" :y="48 + i * 42" width="70" height="26" rx="3" />
        <text class="t-mono" x="350" :y="61 + i * 42">{{ r.no }}</text>
        <text x="420" :y="61 + i * 42">{{ r.c }}</text>
        <text v-if="r.late" class="t-mono t-bad t-end" x="634" :y="61 + i * 42">.late</text>
      </g>
    </svg>
    <p class="fx-note">{{ d.note }}</p>
  </div>
</template>
