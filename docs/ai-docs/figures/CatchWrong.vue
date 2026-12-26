<script setup lang="ts">
// ai-docs/01 全体像:わざと間違えたコードと、見つけたテスト。結果は samples/ai-docs/01/expected.txt
import { computed, ref } from 'vue'

const wrong = [
  ['30 分に満たない分を、切り捨てる', 'C5(31 分)'],
  ['18:00 ちょうどを、昼の料金にする', 'C6、C7(18:00 から、またぐ)'],
  ['始まりの時刻だけで、料金を決める', 'C7(17:00 から 90 分)'],
  ['4 時間ちょうどを、断る', 'C8(240 分)'],
  ['4 時間 30 分まで、受け付ける', 'C9(241 分)']
]
const opts = ['たたき台の 4 件', '人が足した 9 件']
const n = ref(0)
const ok = computed(() => n.value === 1)
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>テスト</span>
      <div class="fx-seg" role="radiogroup" aria-label="テスト">
        <button v-for="(x, i) in opts" :key="x" role="radio" :aria-checked="n === i" @click="n = i">{{ x }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 236" role="img" :aria-label="ok ? '5 種類の間違いを、全部見つけた' : '5 種類の間違いを、1 つも見つけられない'">
      <text class="t-strong" x="12" y="16">わざと間違えたコード</text>
      <text class="t-strong" x="350" y="16">見つけたテスト</text>
      <g v-for="(w, i) in wrong" :key="w[0]">
        <rect class="box" x="12" :y="32 + i * 34" width="300" height="28" rx="4" />
        <text x="26" :y="46 + i * 34">{{ w[0] }}</text>
        <path class="line" :class="ok ? 'good' : 'bad'" :d="`M316 ${46 + i * 34} H 342 m -7 -5 l 7 5 l -7 5`" />
        <rect class="box" :class="ok ? 'good' : 'bad'" x="348" :y="32 + i * 34" width="320" height="28" rx="4" />
        <text :class="ok ? 't-good' : 't-bad'" x="362" :y="46 + i * 34">{{ ok ? '○ ' + w[1] : '× 全部のテストが通ってしまう' }}</text>
      </g>
      <text class="t-end t-strong" :class="ok ? 't-good' : 't-bad'" x="668" y="220">5 種類のうち、見つけたのは {{ ok ? 5 : 0 }}</text>
    </svg>
    <p class="fx-note">{{ ok ? '足したのは、ちょうどの値、1 つ越えた値、昼と夜をまたぐ値。件数ではなく、選び方が効いている。' : '正しいコードでは、4 件とも通る。どの決まりにもテストがある。それでも、間違いには 1 つも気づけない。' }}</p>
  </div>
</template>
