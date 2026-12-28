<script setup lang="ts">
// jvm/02 全体像:ヒープの使用量の形。30 / 60 / 90 MB は samples/jvm/02/expected.txt の 1 行目。ほかの 2 つは形を示すための例
import { computed, ref } from 'vue'

const cases = [
  { b: '正常', low: [30, 32, 30, 31, 30, 32], c: 'good', n: 'GC の後(谷)が、いつも同じ高さに戻る。山の高さは気にしなくてよい。使い捨てのデータが、次の GC を待っているだけ。' },
  { b: 'メモリリーク', low: [30, 45, 60, 75, 90, 105], c: 'bad', n: '谷の高さが、処理した件数に比例して上がっていく。ヒープを 2 倍にしても、落ちるまでの時間が 2 倍になるだけ。' },
  { b: '一度に使いすぎ', low: [30, 31, 30, 118, 30, 31], c: 'accent', n: 'ふだんは平らで、特定の処理のときだけ跳ね上がる。全件を一度に読む検索や CSV 出力を疑う。リークとは直し方が違う。' }
]
const n = ref(1)
const c = computed(() => cases[n.value])
const y = (mb: number) => 172 - mb
const pts = computed(() => c.value.low.flatMap((l, i) => [[70 + i * 98, y(l)], [70 + i * 98 + 92, y(Math.min(146, Math.max(l + 30, 96)))]]))
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>使用量の形</span>
      <div class="fx-seg" role="radiogroup" aria-label="ヒープの使用量の形">
        <button v-for="(x, i) in cases" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 206" role="img" aria-label="時間とヒープの使用量のグラフ。谷が GC の後の量">
      <line class="line" x1="66" x2="664" y1="174" y2="174" />
      <line class="line bad dash" x1="66" x2="664" y1="22" y2="22" />
      <text class="t-sub t-bad" x="70" y="10">ヒープの上限</text>
      <text class="t-sub" x="10" y="100">使用量</text>
      <path class="line" :d="'M' + pts.map(p => p.join(' ')).join(' L ')" />
      <path class="line accent" :d="'M' + c.low.map((l, i) => `${70 + i * 98} ${y(l)}`).join(' L ')" style="stroke-dasharray: 5 4" />
      <circle v-for="(l, i) in c.low" :key="i" class="box" :class="c.c" :cx="70 + i * 98" :cy="y(l)" r="6" />
      <text class="t-sub t-end" x="664" y="192">時間 →</text>
      <text class="t-sub t-accent" x="70" y="192">丸と破線 = GC の後に残った量。見るのはここ</text>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
