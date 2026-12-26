<script setup lang="ts">
// test-process/02 全体像:テストケースの項目を 1 つ隠すと、何に困るか
import { computed, ref } from 'vue'

const items = [
  { k: '確かめること', v: '有料から無料に変わると、送料の欄も変わる' },
  { k: '前提', v: 'test01 でログイン。商品 P003 は 9,999 円、P009 は 1 円' },
  { k: '手順', v: '1. P003 を 1 個入れる 2. P009 を 1 個足す' },
  { k: '期待する結果', v: '1 の後に「送料 800 円」、2 の後に「送料 0 円」' }
]
const hides = [
  { b: 'すべてある', i: -1, n: 'だれが、いつ実施しても、同じ操作をして同じ合否になる。' },
  { b: '確かめること', i: 0, n: '値の意味が分からない。仕様が 8,000 円に変わったとき、どの値に直せばよいか、消してよいかも判断できない。' },
  { b: '前提', i: 1, n: 'P003 の値段が変わっていて、何を試しているのか分からなくなる。環境が変わるたびに結果が変わる。' },
  { b: '手順', i: 2, n: '人によって、まとめて 2 つ入れたり、数量を変えたりする。再計算の不具合は、足したときにしか出ない。' },
  { b: '期待する結果', i: 3, n: '画面に何か出れば OK にしてしまう。「送料 800 円」のままでも、気づかない。' }
]
const n = ref(0)
const h = computed(() => hides[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>隠す項目</span>
      <div class="fx-seg" role="radiogroup" aria-label="隠す項目">
        <button v-for="(x, i) in hides" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ i ? x.b : '隠さない' }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 192" role="img" aria-label="テストケースの 4 つの項目と、隠した項目">
      <text class="t-mono" x="20" y="14">IT-03-1(元の設計: BD-03-2)</text>
      <g v-for="(x, i) in items" :key="x.k">
        <rect class="box" :class="h.i === i ? 'bad' : ''" x="20" :y="28 + i * 40" width="640" height="34" rx="4" />
        <text class="t-strong" x="34" :y="45 + i * 40">{{ x.k }}</text>
        <text :class="h.i === i ? 't-bad' : ''" x="160" :y="45 + i * 40">{{ h.i === i ? '(書かれていない)' : x.v }}</text>
      </g>
    </svg>
    <p class="fx-note">{{ h.n }}</p>
  </div>
</template>
