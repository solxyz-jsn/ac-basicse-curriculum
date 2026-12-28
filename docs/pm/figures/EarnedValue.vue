<script setup lang="ts">
// pm/03 全体像:samples/pm/03/expected.txt
import { computed, ref } from 'vue'

const pv = [20, 40, 60, 80, 100]
const ac = [22, 45, 70, 96, 124]
const ways = [
  { b: '担当者が答えた %', ev: [18, 36, 52, 68, 88], spi: '0.88', cpi: '0.71', all: 282, n: '「90%」が 3 週続いた作業があり、終わったことになっていない量まで数えている。遅れは小さく見える。' },
  { b: '始めたら 50%、終わったら 100%', ev: [10, 30, 40, 60, 70], spi: '0.70', cpi: '0.56', all: 354, n: '終わったと確かめられるものだけが 100%。同じ 5 週目でも、遅れがはっきり出る。見通しは 72 人日も違う。' }
]
const n = ref(0)
const c = computed(() => ways[n.value])
const x = (w: number) => 60 + w * 88
const y = (v: number) => 176 - v * 1.2
const path = (v: number[]) => 'M' + x(0) + ' ' + y(0) + v.map((p, i) => ' L' + x(i + 1) + ' ' + y(p)).join('')
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>「終わった量」の数え方</span>
      <div class="fx-seg" role="radiogroup" aria-label="終わった量の数え方">
        <button v-for="(k, i) in ways" :key="k.b" role="radio" :aria-checked="n === i" @click="n = i">{{ k.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 224" role="img" aria-label="5 週目までの、計画の量、終わった量、かかった量の折れ線">
      <line class="line" :x1="x(0)" :x2="x(5)" y1="176" y2="176" />
      <text v-for="w in 5" :key="w" class="t-sub t-mid" :x="x(w)" y="190">{{ w }} 週</text>
      <path class="line dash" :d="path(pv)" />
      <path class="line bad" :d="path(ac)" />
      <path class="line good" :d="path(c.ev)" style="stroke-width: 3" />
      <text class="t-bad" :x="x(5) + 10" :y="y(124)">かかった量 AC 124</text>
      <text :x="x(5) + 10" :y="y(100)">計画の量 PV 100</text>
      <text class="t-good" :x="x(5) + 10" :y="y(c.ev[4]) + (c.ev[4] > 80 ? 6 : 0)">終わった量 EV {{ c.ev[4] }}</text>
      <text class="t-strong t-bad" x="16" y="214">進み具合 SPI {{ c.spi }}、使い方 CPI {{ c.cpi }}。このままなら、200 人日の予定が {{ c.all }} 人日</text>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
