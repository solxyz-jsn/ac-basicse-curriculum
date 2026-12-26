<script setup lang="ts">
// java-modern/06 全体像:100 件の「0.1 秒待つ仕事」を、プール 10 本と仮想スレッドで動かす
// 同時の件数は samples/java-modern/06/Main.java の出力。時間は同じサンプルを 2026年12月に 1 回実行した実測(1053 / 115 ミリ秒)
import { computed, ref } from 'vue'

const virtual = ref(false)
const bars = computed(() => Array.from({ length: 100 }, (_, i) => virtual.value
  ? { x: 110, y: 30 + i * 1.8, h: 1.2 }
  : { x: 110 + Math.floor(i / 10) * 50, y: 30 + (i % 10) * 18, h: 14 }))
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>動かし方</span>
      <div class="fx-seg" role="radiogroup" aria-label="仕事の動かし方">
        <button role="radio" :aria-checked="!virtual" @click="virtual = false">スレッド 10 本のプール</button>
        <button role="radio" :aria-checked="virtual" @click="virtual = true">仮想スレッド</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 272" role="img" aria-label="100 件の仕事が、時間の流れの中でいつ動くか">
      <text class="t-sub" x="20" y="38">{{ virtual ? '100 件が' : '10 件ずつ' }}</text>
      <text class="t-sub" x="20" y="56">{{ virtual ? '同時に待つ' : '順番に待つ' }}</text>
      <rect v-for="(b, i) in bars" :key="i" class="box" :class="virtual ? 'good' : 'accent'" :x="b.x" :y="b.y" width="46" :height="b.h" style="stroke-width: 0.5" />
      <line class="line" x1="110" x2="630" y1="218" y2="218" />
      <g v-for="t in [0, 2, 4, 6, 8, 10]" :key="t">
        <line class="line" :x1="110 + t * 50" :x2="110 + t * 50" y1="218" y2="223" />
        <text class="t-sub t-mid" :x="110 + t * 50" y="234">{{ (t / 10).toFixed(1) }} 秒</text>
      </g>
      <text class="t-strong" :class="virtual ? 't-good' : ''" x="110" y="254">同時に最大 {{ virtual ? 100 : 10 }} 件、実測で約 {{ virtual ? '0.12' : '1.05' }} 秒</text>
    </svg>
    <p class="fx-note">{{ virtual ? '1 件ごとにスレッドを作っても、待っている間は OS のスレッドを使わない。100 件がいっせいに待てる。' : '10 本のスレッドが、返事を待つだけで埋まる。残りの 90 件は、空くのを待っている。CPU はほとんど使っていない。' }}</p>
  </div>
</template>
