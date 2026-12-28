<script setup lang="ts">
// concurrency/02:商品画面の 3 つの問い合わせ(300 / 300 / 1000 ミリ秒)。samples/concurrency/02/Main.java
import { computed, ref } from 'vue'

const cases = [
  { b: '順番に', bars: [[0, 300], [300, 300], [600, 1000]], end: 1600, c: '', n: '待ち時間が、そのまま足し算になる。' },
  { b: '同時に', bars: [[0, 300], [0, 300], [0, 1000]], end: 1000, c: 'accent', n: '全体の時間は、いちばん遅い 1 つで決まる。ほかを速くしても、画面は速くならない。' },
  { b: '同時に + 打ち切り', bars: [[0, 300], [0, 300], [0, 500]], end: 500, c: 'good', n: 'なくても困らないものは待たない。ただし、打ち切っても問い合わせそのものは裏で続いていて、スレッドを 1 本使っている。' }
]
const n = ref(0)
const c = computed(() => cases[n.value])
const x = (ms: number) => 120 + ms * 0.33
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>呼び方</span>
      <div class="fx-seg" role="radiogroup" aria-label="3 つの問い合わせの呼び方">
        <button v-for="(k, i) in cases" :key="k.b" role="radio" :aria-checked="n === i" @click="n = i">{{ k.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 180" role="img" aria-label="商品名、在庫、おすすめの 3 つの問い合わせにかかる時間">
      <g v-for="(name, i) in ['商品名', '在庫', 'おすすめ']" :key="name">
        <text x="16" :y="28 + i * 38">{{ name }}</text>
        <rect class="box" :class="i === 2 ? 'accent' : ''" :x="x(c.bars[i][0])" :y="14 + i * 38" :width="c.bars[i][1] * 0.33" height="28" rx="5" />
        <rect v-if="n === 2 && i === 2" class="box" :x="x(500)" :y="14 + i * 38" :width="500 * 0.33" height="28" rx="5" style="stroke-dasharray: 4 4" />
        <text v-if="n === 2 && i === 2" class="t-sub t-mid" :x="x(750)" :y="28 + i * 38">裏で続いている</text>
      </g>
      <line class="line" x1="120" x2="660" y1="132" y2="132" />
      <text v-for="t in [0, 500, 1000, 1500]" :key="t" class="t-sub t-mid" :x="x(t)" y="146">{{ t / 1000 }} 秒</text>
      <line class="line accent" :x1="x(c.end)" :x2="x(c.end)" y1="6" y2="132" />
      <text class="t-strong t-accent" x="16" y="168">画面が出るまで 約 {{ c.end / 1000 }} 秒</text>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
