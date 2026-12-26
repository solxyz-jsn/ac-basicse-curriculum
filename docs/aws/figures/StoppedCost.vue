<script setup lang="ts">
// aws/03 全体像:使わない 2 週間に、課金の対象になる時間。値は samples/aws/03/expected.txt
import { computed, ref } from 'vue'

const cases = [
  { b: '何もしない', h: [336, 336, 336, 336, 336], n: 'だれも使っていないのに、2 週間分が全部かかる。いちばん多い、費用のむだ。' },
  { b: '全部「停止」した', h: [0, 336, 168, 336, 336], n: 'RDS は、7 日続けて止まると自動で起動した。NAT ゲートウェイと ALB には、停止がない。' },
  { b: '写しを取って消した', h: [0, 0, 0, 0, 0], n: '写しの保管の費用だけが残る。テンプレートがあるので、使う日に同じものを作り直せる。' }
]
const names = ['EC2 の利用料', 'EC2 のディスク', 'RDS の利用料', 'RDS のディスク', 'NAT と ALB']
const n = ref(1)
const c = computed(() => cases[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>したこと</span>
      <div class="fx-seg" role="radiogroup" aria-label="したこと">
        <button v-for="(x, i) in cases" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 206" role="img" aria-label="5 つのものの、2 週間のうち課金の対象になる時間">
      <text class="t-sub t-mid" style="font-size: 12px" x="150" y="12">初日</text>
      <text class="t-sub t-mid" style="font-size: 12px" x="354" y="12">7 日</text>
      <text class="t-sub t-mid" style="font-size: 12px" x="558" y="12">14 日</text>
      <g v-for="(name, i) in names" :key="name">
        <text x="12" :y="42 + i * 36">{{ name }}</text>
        <rect class="box dash" x="150" :y="28 + i * 36" width="408" height="28" rx="4" />
        <rect v-if="c.h[i]" class="box bad" :x="558 - (408 * c.h[i]) / 336" :y="28 + i * 36" :width="(408 * c.h[i]) / 336" height="28" rx="4" />
        <text class="t-end" :class="c.h[i] ? 't-bad' : 't-good'" x="668" :y="42 + i * 36">{{ c.h[i] }} 時間</text>
        <text v-if="c.h[i] === 168" class="t-mid t-bad" style="font-size: 12px" x="456" :y="42 + i * 36">自動で起動</text>
      </g>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
