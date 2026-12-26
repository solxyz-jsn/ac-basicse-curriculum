<script setup lang="ts">
// cs/01:件数が増えると、比べる回数がどう増えるか。回数は samples/cs/01/expected.txt
import { computed, ref } from 'vue'

const data = [
  { n: 10, pairs: 45, set: 10, times: '4.5' },
  { n: 1000, pairs: 499500, set: 1000, times: '約 500' },
  { n: 10000, pairs: 49995000, set: 10000, times: '約 5,000' }
]
const k = ref(0)
const d = computed(() => data[k.value])
const fmt = (x: number) => x.toLocaleString('en-US')
const W = 420
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>商品コードの件数</span>
      <div class="fx-seg" role="radiogroup" aria-label="商品コードの件数">
        <button v-for="(x, i) in data" :key="x.n" role="radio" :aria-checked="k === i" @click="k = i">{{ fmt(x.n) }} 件</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 120" role="img" aria-label="重複を調べるときに比べた回数の、2 つの方法での違い">
      <text class="t-strong" x="20" y="30">総当たり</text>
      <rect class="box bad" x="110" y="14" :width="W" height="32" rx="4" />
      <text class="t-strong t-bad" :x="120 + W" y="30">{{ fmt(d.pairs) }} 回</text>
      <text class="t-strong" x="20" y="80">HashSet</text>
      <rect class="box good" x="110" y="64" :width="Math.max(2, W * d.set / d.pairs)" height="32" rx="2" />
      <text class="t-strong t-good" :x="122 + Math.max(2, W * d.set / d.pairs)" y="80">{{ fmt(d.set) }} 回</text>
    </svg>
    <p class="fx-note">{{ k === 0 ? '10 件では、差が気にならない。開発中のテストデータは、たいていこの大きさ。' : `総当たりは、HashSet の${d.times} 倍。件数が 10 倍になると、HashSet は 10 倍、総当たりは 100 倍になる。` }}</p>
  </div>
</template>
