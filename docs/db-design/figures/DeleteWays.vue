<script setup lang="ts">
// db-design/04 全体像:消し方ごとの、その後。金額は samples/db-design/04/forget.sql(1000, 500, 300。A002 を消す)
import { computed, ref } from 'vue'

const ways = [
  { b: '消した印を付ける', row: 'A002  500 円  deleted = true', c: 'bad', q: ['条件を書いた SQL: 1,300 円', '書き忘れた SQL: 1,800 円'], k: '消したことだけ', n: '2 つの SQL は、どちらもエラーにならない。すべての SQL が、永久に条件を背負う。' },
  { b: '本当に消す', row: '(行がない)', c: 'good', q: ['どう書いても: 1,300 円'], k: '何も残らない', n: '後で見る必要がなければ、いちばん間違えにくい。使われている行なら、外部キーが止めてくれる。' },
  { b: '業務の状態にする', row: 'A002  500 円  取消 12/8 二重登録', c: 'accent', q: ['売上: 取消を除いて 1,300 円', '取消の一覧: 500 円(二重登録)'], k: 'いつ、なぜ取り消したか', n: '条件が要るのは同じ。ただし「取消は売上に入れない」という業務の決まりなので、忘れにくく、取消の件数も調べられる。' }
]
const n = ref(0)
const w = computed(() => ways[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>受注 A002 の消し方</span>
      <div class="fx-seg" role="radiogroup" aria-label="受注の消し方">
        <button v-for="(x, i) in ways" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 160" role="img" aria-label="消した後の表の中身と、売上の SQL の結果、残る情報">
      <text class="t-strong" x="20" y="14">表の中身</text>
      <rect class="box" x="20" y="28" width="280" height="30" rx="4" />
      <text class="t-mono" x="34" y="43">A001 1000 円</text>
      <rect class="box" :class="n === 1 ? 'dash' : w.c" x="20" y="62" width="280" height="30" rx="4" />
      <text :class="n === 1 ? 't-sub' : 't-' + w.c" x="34" y="77">{{ w.row }}</text>
      <rect class="box" x="20" y="96" width="280" height="30" rx="4" />
      <text class="t-mono" x="34" y="111">A003 300 円</text>
      <path class="line" d="M306 77 H 346 m -8 -6 l 8 6 l -8 6" />
      <text class="t-strong" x="360" y="14">売上を出すと</text>
      <g v-for="(q, i) in w.q" :key="q">
        <rect class="box" :class="n === 0 && i === 1 ? 'bad' : 'good'" x="360" :y="28 + i * 38" width="300" height="32" rx="4" />
        <text :class="n === 0 && i === 1 ? 't-bad' : 't-good'" x="374" :y="44 + i * 38">{{ q }}</text>
      </g>
      <text class="t-sub" x="20" y="148">後で分かること:</text>
      <text x="130" y="148">{{ w.k }}</text>
    </svg>
    <p class="fx-note">{{ w.n }}</p>
  </div>
</template>
