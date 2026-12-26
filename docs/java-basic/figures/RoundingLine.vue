<script setup lang="ts">
// java-basic/06:丸め方式ごとに、正と負の端数がどちらへ丸められるか
import { computed, ref } from 'vue'

type M = 'HALF_UP' | 'HALF_EVEN' | 'DOWN' | 'FLOOR'
const m = ref<M>('HALF_UP')
const inputs = [-2.5, -1.5, 1.5, 2.5]
// BigDecimal.setScale(0, mode) を Java 21 で実行した結果
const table: Record<M, number[]> = {
  HALF_UP: [-3, -2, 2, 3],
  HALF_EVEN: [-2, -2, 2, 2],
  DOWN: [-2, -1, 1, 2],
  FLOOR: [-3, -2, 1, 2]
}
const name: Record<M, string> = { HALF_UP: '四捨五入', HALF_EVEN: '銀行丸め(偶数丸め)', DOWN: '切り捨て(0 方向)', FLOOR: '切り捨て(負の方向)' }
const out = computed(() => table[m.value])
const x = (v: number) => 370 + v * 90
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>RoundingMode</span>
      <div class="fx-seg" role="radiogroup" aria-label="RoundingMode">
        <button v-for="k in (['HALF_UP', 'HALF_EVEN', 'DOWN', 'FLOOR'] as M[])" :key="k" role="radio" :aria-checked="m === k" @click="m = k">{{ k }}</button>
      </div>
      <span>{{ name[m] }}</span>
    </div>
    <svg class="fx" viewBox="0 0 680 190" role="img" aria-label="-2.5、-1.5、1.5、2.5 が、選んだ丸め方式で数直線上のどの整数になるか">
      <defs>
        <marker id="rl-a" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="6" markerHeight="6" orient="auto">
          <path class="arrowhead" d="M2 1L8 5L2 9" />
        </marker>
      </defs>
      <text class="t-sub" x="20" y="34">元の値</text>
      <text class="t-sub" x="20" y="150">丸めた値</text>
      <g v-for="(v, i) in inputs" :key="i">
        <circle class="box accent" :cx="x(v)" cy="34" r="5" />
        <text class="t-mono t-mid" :x="x(v)" y="14">{{ v }}</text>
        <path class="line accent" :d="`M${x(v)} 42 L${x(out[i])} 128`" marker-end="url(#rl-a)" />
      </g>
      <line class="line" x1="80" y1="140" x2="660" y2="140" />
      <g v-for="n in 7" :key="n">
        <line class="line" :x1="x(n - 4)" y1="134" :x2="x(n - 4)" y2="146" />
        <text class="t-mono t-mid" :class="out.includes(n - 4) ? 't-accent' : ''" :x="x(n - 4)" y="166">{{ n - 4 }}</text>
      </g>
    </svg>
    <p class="fx-note">
      正の値だけを見ると DOWN と FLOOR は同じだが、負の値(返金、値引き、マイナス伝票)で結果が分かれる。
      丸め方式は「どれでも同じ」ではなく、設計書で決める値。
    </p>
  </div>
</template>
