<script setup lang="ts">
// sec/05 全体像:指摘の順番の決め方。点数と結果は samples/sec/05/expected.txt
import { computed, ref } from 'vue'

const items = [
  { b: 'V-03 古い部品', s: 9.8, rep: 'していない', reach: '—', out: '先に、自分たちで確かめる', c: 'accent', n: '点数はいちばん高い。しかし、名前と版だけの報告で、使っている機能に関係があるかは、まだ分からない。' },
  { b: 'V-01 SQL', s: 8.8, rep: 'した', reach: '外から届く。個人情報', out: '公開の前に直す', c: 'bad', n: '確かめられていて、届いて、漏れるものが重い。公開済みなら、止めることも考える。' },
  { b: 'V-04 他人の受注', s: 6.5, rep: 'した', reach: '外から届く。個人情報', out: '公開の前に直す', c: 'bad', n: '点数は中くらい。それでも、URL を 1 文字変えるだけで、今日できてしまう。' },
  { b: 'V-02 XSS', s: 6.1, rep: 'した', reach: '外から届く。公開の情報', out: '期限を決めて直す', c: 'accent', n: 'お知らせの画面には、漏れて困る情報がない。ただし、ほかの画面と同じサイトにあるので、放っておかない。' },
  { b: 'V-05 版の表示', s: 0, rep: 'した', reach: '被害がない', out: '受け入れるかを決めて、理由を残す', c: 'good', n: '直さないと決めてもよい。決めた人と、見直す日を残す。' }
]
const n = ref(0)
const f = computed(() => items[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>指摘</span>
      <div class="fx-seg" role="radiogroup" aria-label="指摘">
        <button v-for="(x, i) in items" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 190" role="img" aria-label="点数、再現、事情から、することを決める流れ">
      <text class="t-sub" x="20" y="12">CVSS の点数</text>
      <rect class="box" x="20" y="24" width="640" height="24" rx="4" />
      <rect class="box accent" x="20" y="24" :width="Math.max(4, f.s * 64)" height="24" rx="4" />
      <text class="t-strong halo" x="32" y="36">{{ f.s.toFixed(1) }}</text>
      <text class="t-sub" x="20" y="76">1 自分たちで試したか</text>
      <rect class="box" :class="f.rep === 'した' ? 'good' : 'bad'" x="20" y="88" width="200" height="36" rx="6" />
      <text class="t-mid" :class="f.rep === 'した' ? 't-good' : 't-bad'" x="120" y="106">{{ f.rep }}</text>
      <path class="line" d="M228 106 H 262 m -8 -6 l 8 6 l -8 6" />
      <text class="t-sub" x="270" y="76">2 届くか、何が漏れるか</text>
      <rect class="box" :class="f.reach === '—' ? 'dash' : ''" x="270" y="88" width="390" height="36" rx="6" />
      <text class="t-mid" x="465" y="106">{{ f.reach }}</text>
      <rect class="box" :class="f.c" x="20" y="144" width="640" height="40" rx="6" />
      <text class="t-strong" :class="'t-' + f.c" x="36" y="164">{{ f.out }}</text>
    </svg>
    <p class="fx-note">{{ f.n }}</p>
  </div>
</template>
