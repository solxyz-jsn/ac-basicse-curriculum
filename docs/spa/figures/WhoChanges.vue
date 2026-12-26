<script setup lang="ts">
// spa/01 全体像:保存を押す前の一覧。結果は samples/spa/01/check.out
import { computed, ref } from 'vue'

const cases = [
  { b: '渡されたものを書き換える', ok: false, list: '99', arrow: '同じものを見ている', n: 'まだ保存していないのに、一覧まで変わった。取消を押しても、元の 12000 はどこにも残っていない。' },
  { b: '自分で持ち、伝える', ok: true, list: '12000', arrow: '保存を押したら伝える', n: '編集中の 99 は、編集の部品だけのもの。取消なら捨てるだけ。保存のときに、親が自分で変える。' }
]
const n = ref(0)
const c = computed(() => cases[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>編集の部品</span>
      <div class="fx-seg" role="radiogroup" aria-label="編集の部品">
        <button v-for="(x, i) in cases" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 196" role="img" :aria-label="`99 と入力した時点で、一覧の金額は ${c.list}`">
      <rect class="box dash" x="12" y="24" width="270" height="160" rx="8" />
      <text class="t-strong" x="26" y="42">親(一覧の画面)</text>
      <rect class="box" :class="c.ok ? 'good' : 'bad'" x="30" y="62" width="234" height="44" rx="6" />
      <text class="t-mono" x="44" y="84">A001 の金額</text>
      <text class="t-end t-mono t-strong" :class="c.ok ? 't-good' : 't-bad'" x="250" y="84">{{ c.list }}</text>
      <text class="t-sub" style="font-size: 12px" x="44" y="126">{{ c.ok ? '保存されるまで、変わらない' : '保存の前に、変わってしまった' }}</text>
      <rect class="box dash" x="418" y="24" width="250" height="160" rx="8" />
      <text class="t-strong" x="432" y="42">子(編集の部品)</text>
      <rect class="box accent" x="436" y="62" width="214" height="44" rx="6" />
      <text class="t-sub" x="450" y="84">入力欄</text>
      <text class="t-end t-mono t-strong t-accent" x="636" y="84">99</text>
      <rect class="box" x="436" y="124" width="80" height="34" rx="6" />
      <text class="t-mid" x="476" y="141">保存</text>
      <text class="t-sub" style="font-size: 12px" x="528" y="141">まだ押していない</text>
      <template v-if="!c.ok">
        <path class="line bad" d="M430 84 H 272 m 8 -6 l -8 6 l 8 6 M 422 78 l 8 6 l -8 6" />
        <text class="t-mid t-bad" style="font-size: 12px" x="350" y="68">{{ c.arrow }}</text>
      </template>
      <template v-else>
        <path class="line" d="M272 72 H 430 m -8 -6 l 8 6 l -8 6" />
        <text class="t-mid t-sub" style="font-size: 12px" x="350" y="57">はじめの値を渡す</text>
        <path class="line good dash" d="M430 141 H 272 m 8 -6 l -8 6 l 8 6" />
        <text class="t-mid t-good" style="font-size: 12px" x="350" y="160">{{ c.arrow }}</text>
      </template>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
