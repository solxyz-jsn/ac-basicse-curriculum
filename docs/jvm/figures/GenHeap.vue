<script setup lang="ts">
// jvm/01 全体像:若い領域と古い領域。オブジェクトの並びは仕組みを示すための例
import { computed, ref } from 'vue'

// 1 文字 = 1 つのオブジェクト。L = まだ使っている、d = もう使っていない
const steps = [
  { b: '1. たまる', eden: 'ddLddddLdddLdddd', surv: '', old: 'LL', n: '作ったオブジェクトは、まず Eden に入る。業務の処理で作るものは、ほとんどが 1 件の処理の間しか使われない。' },
  { b: '2. 若い領域の GC', eden: '', surv: 'LLL', old: 'LL', n: 'Eden がいっぱいになると、まだ使っている 3 つだけを Survivor へ写し、Eden を丸ごと空ける。残すものが少ないほど、早く終わる。' },
  { b: '3. 生き残りが移る', eden: 'dLddddddd', surv: 'L', old: 'LLLLL', n: '何回か GC を生き延びたものは、「長く使う」とみなして Old へ移す。マスターのキャッシュや、ログイン中の利用者の情報がここに入る。' },
  { b: '4. Old が埋まる', eden: 'ddL', surv: 'L', old: 'LLLLLLLLLLLLLLLLLLLLLLLL', n: '使い終わったのに手放していないものは、Old にたまり続ける。GC は「まだ使っている」と判断するので、消せない。最後は OutOfMemoryError になる。' }
]
const n = ref(0)
const s = computed(() => steps[n.value])
const areas = computed(() => [
  { t: 'Eden', x: 16, w: 262, c: 9, v: s.value.eden },
  { t: 'Survivor', x: 290, w: 96, c: 3, v: s.value.surv },
  { t: 'Old(古い領域)', x: 398, w: 266, c: 9, v: s.value.old }
])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>時間</span>
      <div class="fx-seg" role="radiogroup" aria-label="ヒープの様子">
        <button v-for="(x, i) in steps" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 176" role="img" aria-label="ヒープの Eden、Survivor、Old の 3 つの領域に入っているオブジェクト">
      <g v-for="a in areas" :key="a.t">
        <text class="t-strong" :x="a.x" y="16">{{ a.t }}</text>
        <rect class="box" :class="n === 3 && a.x === 398 ? 'bad' : ''" :x="a.x" y="32" :width="a.w" height="104" rx="8" />
        <rect v-for="(o, i) in a.v.split('')" :key="i" class="box" :class="o === 'L' ? 'accent' : ''" :x="a.x + 10 + (i % a.c) * 28" :y="42 + Math.floor(i / a.c) * 30" width="22" height="22" rx="4" :style="o === 'd' ? 'stroke-dasharray: 3 3' : ''" />
      </g>
      <rect class="box accent" x="16" y="150" width="16" height="16" rx="3" />
      <text class="t-sub" x="40" y="158">まだ使っている(どこかから参照されている)</text>
      <rect class="box" x="330" y="150" width="16" height="16" rx="3" style="stroke-dasharray: 3 3" />
      <text class="t-sub" x="354" y="158">もう使っていない(GC が片付ける)</text>
    </svg>
    <p class="fx-note">{{ s.n }}</p>
  </div>
</template>
