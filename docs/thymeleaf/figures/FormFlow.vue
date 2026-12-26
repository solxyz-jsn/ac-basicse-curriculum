<script setup lang="ts">
// thymeleaf/03 全体像:操作ごとの URL と返る画面。動きは samples/thymeleaf/03 の OrderFormController と .out
import { computed, ref } from 'vue'

const acts = [
  { b: '開く', req: 'GET /orders/new', from: -1, to: 0, data: '空の OrderForm', n: '空のフォームを渡す。渡さないと、th:object の相手がなくてエラーになる。' },
  { b: '誤りあり', req: 'POST /orders/confirm', from: 0, to: 0, data: '数量 1000 と、「数量は 1〜999 で入力してください」', n: '同じ入力画面を返す。入れた値と、誤りの説明が一緒に出る。' },
  { b: '確認へ', req: 'POST /orders/confirm', from: 0, to: 1, data: '得意先と数量(画面の文字と hidden)', n: 'まだ登録していない。値を hidden に入れて、次に送れるようにしておく。' },
  { b: '戻る', req: 'POST /orders(back 付き)', from: 1, to: 0, data: '入れた値', n: 'ブラウザーの戻るではなく、ボタンで戻る。hidden の値を送り返すので、入力が残る。' },
  { b: '登録する', req: 'POST /orders → 302', from: 1, to: 2, data: '受注番号 A001(1 回だけ)', n: 'もう一度確かめてから登録し、画面ではなく「/orders/complete へ移動して」と返す。' }
]
const screens = [{ t: '入力', u: 'orders/input' }, { t: '確認', u: 'orders/confirm' }, { t: '完了', u: 'orders/complete' }]
const n = ref(0)
const a = computed(() => acts[n.value])
const X = (i: number) => 20 + i * 234
const path = computed(() => {
  const { from, to } = a.value
  if (from === -1) return 'M106 34 V 66 m -5 -7 l 5 7 l 5 -7'
  if (from === to) return 'M66 70 C 66 28 146 28 146 66 m -6 -7 l 6 7 l 4 -8'
  return to > from ? `M${X(from) + 176} 100 H ${X(to) - 6} m -8 -6 l 8 6 l -8 6` : `M${X(from) - 6} 100 H ${X(to) + 178} m 8 -6 l -8 6 l 8 6`
})
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>操作</span>
      <div class="fx-seg" role="radiogroup" aria-label="利用者の操作">
        <button v-for="(x, i) in acts" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 216" role="img" aria-label="入力、確認、完了の 3 つの画面の間の移動と、送られるもの">
      <text class="t-mono" x="200" y="20">{{ a.req }}</text>
      <g v-for="(s, i) in screens" :key="s.t">
        <rect class="box" :class="i === a.to ? (n === 1 ? 'bad' : 'accent') : ''" :x="X(i)" y="70" width="172" height="60" rx="8" />
        <text class="t-strong t-mid" :class="i === a.to ? (n === 1 ? 't-bad' : 't-accent') : ''" :x="X(i) + 86" y="90">{{ s.t }}</text>
        <text class="t-sub t-mid" :x="X(i) + 86" y="113">{{ s.u }}</text>
      </g>
      <path class="line" :class="n === 1 ? 'bad' : 'accent'" :d="path" />
      <rect class="box" x="20" y="158" width="640" height="46" rx="6" />
      <text class="t-sub" x="34" y="181">次の画面に渡るもの:</text>
      <text x="176" y="181">{{ a.data }}</text>
    </svg>
    <p class="fx-note">{{ a.n }}</p>
  </div>
</template>
