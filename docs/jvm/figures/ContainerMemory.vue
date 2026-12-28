<script setup lang="ts">
// jvm/05 全体像:2 GB のコンテナの内訳。samples/jvm/05/Main.java の MemoryPlan と同じ計算
import { computed, ref } from 'vue'

const percents = [50, 60, 70, 80]
const n = ref(2)
const heap = computed(() => Math.floor(2048 * percents[n.value] / 100))
const parts = computed(() => {
  let at = 0
  return [['ヒープ', heap.value, 'accent'], ['クラス', 256, ''], ['コード', 240, ''], ['スタック', 200, '']].map(([t, mb, c]) => {
    const p = { t, mb: mb as number, c, x: at }
    at += mb as number
    return p
  })
})
const total = computed(() => heap.value + 696)
const ok = computed(() => total.value <= 2048)
const S = 0.27
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>MaxRAMPercentage</span>
      <div class="fx-seg" role="radiogroup" aria-label="ヒープに使う割合">
        <button v-for="(p, i) in percents" :key="p" role="radio" :aria-checked="n === i" @click="n = i">{{ p }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 150" role="img" aria-label="2 GB のコンテナの中の、ヒープとヒープ以外のメモリの合計">
      <line class="line bad" :x1="16 + 2048 * S" :x2="16 + 2048 * S" y1="22" y2="102" style="stroke-width: 2.5" />
      <g v-for="p in parts" :key="p.t">
        <rect class="box" :class="p.c" :x="16 + p.x * S" y="34" :width="p.mb * S" height="56" />
        <text class="t-mid halo" :x="16 + (p.x + p.mb / 2) * S" y="52">{{ p.t }}</text>
        <text class="t-sub t-mid halo" :x="16 + (p.x + p.mb / 2) * S" y="74">{{ p.mb }}</text>
      </g>
      <text class="t-sub t-mid t-bad" :x="16 + 2048 * S" y="12">コンテナの上限 2048 MB</text>
      <text class="t-strong" :class="ok ? 't-good' : 't-bad'" x="16" y="126">合計 {{ total }} MB: {{ ok ? '収まる' : 'あふれることがある' }}</text>
    </svg>
    <p class="fx-note">{{ ok ? 'ヒープ以外がいちばん増えたときでも、コンテナの中に収まる。' : 'ヒープが上限まで育つと、コンテナの上限を超える。JVM の外から強制的に止められ、OutOfMemoryError もダンプも残らない。' }}</p>
  </div>
</template>
