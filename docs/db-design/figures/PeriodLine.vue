<script setup lang="ts">
// db-design/05 全体像:期間の端と、選ばれる単価。値は samples/db-design/05 の off_by_one.out(200 と 220 / 220)
import { computed, ref } from 'vue'

const ends = [
  { b: '両端を含む', p: '〜 10/1 を含む', q: '10/1 を含む 〜', hit: ['200 円', '220 円'], c: 'bad', r: '単価が 2 つ。金額が二重に計算される', n: 'BETWEEN で書くと、こうなる。10 月 1 日の受注だけがおかしくなるので、気づきにくい。' },
  { b: '両端を含まない', p: '〜 10/1 を含まない', q: '10/1 を含まない 〜', hit: [], c: 'bad', r: '単価がない。結合すると、受注が消える', n: '結合の相手がいないので、行ごと消える。エラーにはならない。' },
  { b: '始まりだけ含む', p: '〜 10/1 を含まない', q: '10/1 を含む 〜', hit: ['220 円'], c: 'good', r: '単価は 1 つ', n: '前の終わりと、次の始まりに同じ日を書けばよい。重なりも、隙間もない。' }
]
const n = ref(0)
const e = computed(() => ends[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>端の決め方</span>
      <div class="fx-seg" role="radiogroup" aria-label="期間の端の決め方">
        <button v-for="(x, i) in ends" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 196" role="img" aria-label="200 円の期間と 220 円の期間が、10 月 1 日でどうつながるか">
      <text class="t-strong t-mid" x="340" y="14">10/1 の受注</text>
      <path class="line accent dash" d="M340 26 V 132" />
      <rect class="box" x="40" y="36" :width="n === 0 ? 312 : 288" height="38" rx="5" />
      <text class="t-strong" x="56" y="55">200 円</text>
      <text class="t-sub" x="130" y="55">{{ e.p }}</text>
      <rect class="box" :x="n === 1 ? 352 : 328" y="84" :width="n === 1 ? 288 : 312" height="38" rx="5" />
      <text class="t-strong" x="400" y="103">220 円</text>
      <text class="t-sub" x="474" y="103">{{ e.q }}</text>
      <circle class="box accent" cx="340" cy="132" r="5" />
      <rect class="box" :class="e.c" x="20" y="150" width="640" height="38" rx="6" />
      <text class="t-strong" :class="'t-' + e.c" x="36" y="169">{{ e.r }}</text>
      <text class="t-end" :class="'t-' + e.c" x="644" y="169">{{ e.hit.length ? e.hit.join('、') : '(なし)' }}</text>
    </svg>
    <p class="fx-note">{{ e.n }}</p>
  </div>
</template>
