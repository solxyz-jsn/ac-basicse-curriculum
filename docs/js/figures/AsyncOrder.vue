<script setup lang="ts">
// js/02 全体像:返事を待つ間も、画面は動き続ける。await は「この関数の続き」だけを後回しにする
// 順番は samples/js/02/check.out の「書いた順と、動く順」
import { computed, ref } from 'vue'

const step = ref(1)
const d = computed(() => [
  { note: 'fetch を呼ぶと、要求を送るだけで、すぐに次へ進む。戻ってくるのは結果ではなく、「あとで結果が入る」という引換券(Promise)。' },
  { note: 'await で、この関数の続きは後回しになる。画面は止まらず、入力やクリックを受け付ける。' },
  { note: '返事が届くと、await の続きから動き出す。ここで初めて、結果を使える。' }
][step.value])
const code = [
  { t: "status.textContent = '検索しています'", at: 0 },
  { t: 'const response = await fetch(url)', at: 1 },
  { t: 'const orders = await response.json()', at: 2 },
  { t: 'show(orders)', at: 2 }
]
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>時点</span>
      <div class="fx-seg" role="radiogroup" aria-label="見る時点">
        <button v-for="(n, i) in ['送った直後', '返事を待つ間', '届いた後']" :key="n" role="radio" :aria-checked="step === i" @click="step = i">{{ n }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 188" role="img" aria-label="選んだ時点で、検索の関数、画面、サーバーがそれぞれ何をしているか">
      <text class="t-strong" x="20" y="12">検索の関数</text>
      <g v-for="(c, i) in code" :key="c.t">
        <rect class="box" :class="c.at === step ? 'accent' : ''" :opacity="c.at > step ? 0.5 : 1" x="20" :y="26 + i * 40" width="350" height="32" rx="4" />
        <text class="t-mono" x="32" :y="42 + i * 40">{{ c.t }}</text>
      </g>
      <text class="t-strong" x="400" y="12">画面</text>
      <rect class="box good" x="400" y="26" width="260" height="60" rx="6" />
      <text class="t-strong" x="414" y="46">{{ ['検索しています', '検索しています', 'A002 若松工業 80,000 円'][step] }}</text>
      <text class="t-sub" x="414" y="70">{{ step === 1 ? '入力もクリックもできる' : '表示を更新する' }}</text>
      <text class="t-strong" x="400" y="108">サーバー</text>
      <rect class="box" :class="step === 1 ? 'accent' : ''" x="400" y="122" width="260" height="56" rx="6" />
      <text x="414" y="150">{{ ['要求が向かっている', '受注を探している', '返事を返し終えた'][step] }}</text>
    </svg>
    <p class="fx-note">{{ d.note }}</p>
  </div>
</template>
