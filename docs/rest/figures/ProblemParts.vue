<script setup lang="ts">
// rest/03 全体像:エラーの返事と、読む人。JSON は samples/rest/03/problem.out の項目の誤りと同じ項目(並びは読みやすく変えた)
import { computed, ref } from 'vue'

const lines = [
  { k: 'type', v: '"https://api.example.com/problems/invalid-request"' },
  { k: 'title', v: '"Bad Request"' },
  { k: 'status', v: '400' },
  { k: 'code', v: '"INVALID_REQUEST"' },
  { k: 'detail', v: '"入力に誤りがあります"' },
  { k: 'errors', v: '[{"field": "quantity", "message": "999 以下の値にしてください"}, …]' }
]
const who = [
  { b: 'プログラム', on: ['status', 'code'], n: 'status で大きく分け、code で細かく分ける。どちらも、後から変えないと約束する。' },
  { b: '画面の利用者', on: ['detail', 'errors'], n: 'field の入力欄のそばに、message を出す。文は、後から分かりやすく直してよい。' },
  { b: '調べる開発者', on: ['type', 'title', 'code'], n: 'type の URL を開くと、説明のページが見られるようにしておく。ログの検索には、code を使う。' }
]
const n = ref(0)
const w = computed(() => who[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>読む人</span>
      <div class="fx-seg" role="radiogroup" aria-label="エラーの返事を読む人">
        <button v-for="(x, i) in who" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 214" role="img" aria-label="エラーの JSON の項目のうち、選んだ人が見るところ">
      <text class="t-mono t-sub" x="20" y="12">Content-Type: application/problem+json</text>
      <g v-for="(l, i) in lines" :key="l.k">
        <rect class="box" :class="w.on.includes(l.k) ? 'accent' : ''" :opacity="w.on.includes(l.k) ? 1 : 0.45" x="20" :y="26 + i * 31" width="640" height="27" rx="4" />
        <text class="t-mono" :class="w.on.includes(l.k) ? 't-accent' : ''" :opacity="w.on.includes(l.k) ? 1 : 0.55" x="34" :y="40 + i * 31">{{ l.k }}</text>
        <text class="t-mono" :opacity="w.on.includes(l.k) ? 1 : 0.55" x="110" :y="40 + i * 31">{{ l.v }}</text>
      </g>
    </svg>
    <p class="fx-note">{{ w.n }}</p>
  </div>
</template>
