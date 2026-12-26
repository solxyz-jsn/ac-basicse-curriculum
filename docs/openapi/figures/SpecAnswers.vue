<script setup lang="ts">
// openapi/01 全体像:質問と、仕様書の中の答え。内容は samples/openapi/api/order.yaml と excel.yaml
import { computed, ref } from 'vue'

const cases = [
  { b: '状態は何が来る?', hit: [4, 5], ex: '「status」という項目が、そもそもない', n: '来る値を全部並べてあるので、画面の分岐を抜けなく書ける。' },
  { b: '税込み?', hit: [3], ex: '「金額」としか書いていない', n: '単位と税の扱いは、値を見ても分からない。書いた人だけが知っている。' },
  { b: 'まだ出荷前なら?', hit: [1, 6], ex: '必ずある項目が、書かれていない', n: 'required にない項目は、ないことがある。いつ無いのかも、説明に書いてある。' },
  { b: '番号がなかったら?', hit: [7, 8], ex: '失敗の返事が、1 つも書かれていない', n: '404 と、その中身まで決まっている。サーバーがなくても、失敗の画面を作れる。' }
]
const lines = [
  'Order:',
  '  required: [orderNo, customer, orderedOn, amount, status]',
  '  orderNo:   { pattern: "^A[0-9]{3}$" }',
  '  amount:    { minimum: 1, description: 金額(税抜き、円) }',
  '  status:',
  '    enum: [RECEIVED, SHIPPED, CANCELLED]',
  '  shippedOn: { format: date, description: …出荷するまでは項目がない }',
  '/orders/{orderNo} の返事 "404": その番号の受注がない',
  '    { title, status: 404, code: ORDER_NOT_FOUND }'
]
const n = ref(0)
const c = computed(() => cases[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>質問</span>
      <div class="fx-seg" role="radiogroup" aria-label="質問">
        <button v-for="(x, i) in cases" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 290" role="img" aria-label="仕様書の 9 行と、質問の答えになる行">
      <text class="t-strong" x="12" y="14">OpenAPI の仕様書</text>
      <rect class="box" x="12" y="28" width="656" height="206" rx="6" />
      <g v-for="(l, i) in lines" :key="l">
        <rect v-if="c.hit.includes(i)" class="box good" x="18" :y="34 + i * 22" width="644" height="20" rx="3" />
        <text class="t-mono" :class="c.hit.includes(i) ? 't-good' : 't-sub'" style="white-space: pre" x="28" :y="44 + i * 22">{{ l }}</text>
      </g>
      <rect class="box bad" x="12" y="246" width="656" height="36" rx="6" />
      <text class="t-sub" x="28" y="264">Excel から写しただけの仕様書</text>
      <text class="t-end t-bad" x="654" y="264">{{ c.ex }}</text>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
