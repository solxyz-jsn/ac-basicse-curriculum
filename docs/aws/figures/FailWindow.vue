<script setup lang="ts">
// aws/04 全体像:止まってから外れるまで。値は samples/aws/04/expected.txt(確認の直後に止まった場合。1 秒 10 件を 2 台で半分ずつ)
import { computed, ref } from 'vue'

const cases = [
  { b: '30 秒おき(はじめの値)', iv: 30, out: 59, ng: 295, n: '1 回目の失敗では、まだ外さない。2 回目で外れるまでの約 1 分、2 人に 1 人がエラーになる。' },
  { b: '10 秒おき', iv: 10, out: 19, ng: 95, n: '約 3 分の 1 になった。サンプルのテンプレートは、この設定。' },
  { b: '5 秒おき', iv: 5, out: 9, ng: 45, n: 'さらに短い。ただし、10 秒ほど重くなっただけのサーバーも外れ、残りに負荷が集まる。' }
]
const n = ref(0)
const c = computed(() => cases[n.value])
const X = (s: number) => 40 + s * 9.4
const checks = computed(() => Array.from({ length: Math.floor(61 / c.value.iv) }, (_, i) => (i + 1) * c.value.iv - 1))
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>確認の間隔</span>
      <div class="fx-seg" role="radiogroup" aria-label="確認の間隔">
        <button v-for="(x, i) in cases" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 176" role="img" aria-label="AP が止まってから、ロードバランサーが外すまでの時間">
      <text class="t-sub" x="12" y="14">止まった AP に</text>
      <rect class="box bad" :x="X(0)" y="28" :width="X(c.out) - X(0)" height="36" rx="4" />
      <rect v-if="c.out < 55" class="box good" :x="X(c.out)" y="28" :width="X(65) - X(c.out)" height="36" rx="4" />
      <text v-if="c.out > 12" class="t-mid t-bad" :x="(X(0) + X(c.out)) / 2" y="46">送り続ける</text>
      <text v-if="c.out < 55" class="t-mid t-good" :x="(X(c.out) + X(65)) / 2" y="46">送らない(残りの 1 台だけ)</text>
      <path class="line" :d="`M${X(0)} 86 H ${X(65)}`" />
      <g v-for="(t, i) in checks" :key="t">
        <circle class="box" :class="i < 2 ? 'bad' : 'dash'" :cx="X(t)" cy="86" r="6" />
        <text v-if="i < 2" class="t-mid t-bad" style="font-size: 12px" :x="X(t) + (n === 2 && i === 0 ? -8 : n === 2 ? 8 : 0)" y="106">{{ i + 1 }} 回目</text>
      </g>
      <text class="t-sub" style="font-size: 12px" x="12" y="106">{{ n === 2 ? '確認' : 'ALB の確認' }}</text>
      <rect class="box bad" x="40" y="126" width="300" height="40" rx="6" />
      <text class="t-strong t-bad" x="56" y="146">外れるまで {{ c.out }} 秒</text>
      <rect class="box bad" x="352" y="126" width="299" height="40" rx="6" />
      <text class="t-strong t-bad" x="368" y="146">エラーになった {{ c.ng }} 件</text>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
