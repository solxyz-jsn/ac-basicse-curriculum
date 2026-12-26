<script setup lang="ts">
// report/04 全体像:10 万行 × 10 列、メモリー 128 MB。結果は samples/report/04/run.out(箱の数は、割合を示すための絵)
import { ref } from 'vue'

const opts = ['XSSFWorkbook', 'SXSSFWorkbook']
const n = ref(0)
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>書き方</span>
      <div class="fx-seg" role="radiogroup" aria-label="書き方">
        <button v-for="(x, i) in opts" :key="x" role="radio" :aria-checked="n === i" @click="n = i">{{ x }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 196" role="img" :aria-label="n === 0 ? '全部の行をメモリーに持ち、足りなくなる' : '100 行だけを持ち、残りはディスクへ出す'">
      <text class="t-strong" x="12" y="14">メモリー(128 MB)</text>
      <rect class="box" :class="n === 0 ? 'bad' : 'good'" x="12" y="30" width="330" height="120" rx="6" />
      <template v-if="n === 0">
        <rect v-for="i in 60" :key="i" class="box bad" :x="24 + ((i - 1) % 12) * 26" :y="40 + Math.floor((i - 1) / 12) * 21" width="21" height="15" rx="2" />
      </template>
      <template v-else>
        <rect v-for="i in 3" :key="i" class="box good" :x="24 + (i - 1) * 26" y="40" width="21" height="15" rx="2" />
        <text class="t-good" x="24" y="84">新しい 100 行だけ</text>
        <text class="t-sub" style="font-size: 12px" x="24" y="108">何行になっても、増えない</text>
      </template>
      <text class="t-strong" x="440" y="14">ディスク</text>
      <rect class="box" :class="n === 0 ? 'dash' : ''" x="440" y="30" width="228" height="120" rx="6" />
      <template v-if="n === 1">
        <rect v-for="i in 40" :key="i" class="box" :x="452 + ((i - 1) % 8) * 26" :y="40 + Math.floor((i - 1) / 8) * 21" width="21" height="15" rx="2" />
        <path class="line good" d="M348 90 H 434 m -8 -6 l 8 6 l -8 6" />
        <text class="t-mid t-good" style="font-size: 12px" x="391" y="74">古い行から</text>
      </template>
      <text v-else class="t-mid t-sub" x="554" y="90">最後にまとめて書く</text>
      <text class="t-strong" :class="n === 0 ? 't-bad' : 't-good'" x="12" y="178">{{ n === 0 ? '10 万行の途中で、メモリーが足りなくなった' : '10 万行、書けた' }}</text>
    </svg>
    <p class="fx-note">{{ n === 0 ? '1,000 行の試験では、問題なく動く。件数に比例して増えるので、いつか必ず足りなくなる。' : 'もう出した行は、直せない。合計を上に置くなら、先に計算しておく。' }}</p>
  </div>
</template>
