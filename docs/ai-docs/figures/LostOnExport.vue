<script setup lang="ts">
// ai-docs/03 全体像:Excel での見え方と、書き出した文字。文字は samples/ai-docs/03/excel.csv、直した形は spec.md
import { computed, ref } from 'vue'

const cases = [
  { b: '赤字', see: '受注日(赤い文字)', red: true, raw: '受注日', lost: '変更した所だ、という印', fix: 'F2 受注日(変更)', n: '欄外の「赤字は今回の変更点」という注意だけが届き、どれが赤字かは消える。' },
  { b: '〃', see: '〃(上の行は 50)', red: false, raw: '〃', lost: '指しているもの', fix: '日付(2026-12-01 の形)', n: '上の行をまねると、日付が「50 けた」になる。もとの表の書き方が、そもそも間違っていた。' },
  { b: '結合した欄', see: '税は上図のとおり', red: false, raw: ',,,,税は上図のとおり', lost: 'どの項目の話か。図そのもの', fix: 'K1 税 = F3 × 10%。1 円未満は切り捨て', n: '図は、文字として書き出されない。計算の決まりが、丸ごとなくなった。' },
  { b: 'あいまいな言葉', see: '適切な桁数', red: false, raw: '適切な桁数', lost: '何も消えていない。もとから、決まっていない', fix: '整数、1 から 99,999,999', n: '形式を変えても直らない。人が決めて、数で書く。' }
]
const n = ref(0)
const c = computed(() => cases[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>欄</span>
      <div class="fx-seg" role="radiogroup" aria-label="欄">
        <button v-for="(x, i) in cases" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 196" role="img" :aria-label="`Excel では ${c.see}、届く文字は ${c.raw}。失われるもの: ${c.lost}`">
      <text class="t-sub" x="12" y="14">Excel で見えるもの</text>
      <rect class="box" x="12" y="26" width="300" height="44" rx="6" />
      <text class="t-strong" :class="c.red ? 't-bad' : ''" x="28" y="48">{{ c.see }}</text>
      <path class="line" d="M318 48 H 360 m -8 -6 l 8 6 l -8 6" />
      <text class="t-sub" x="368" y="14">文字として届くもの</text>
      <rect class="box" x="368" y="26" width="300" height="44" rx="6" />
      <text class="t-mono" x="384" y="48">{{ c.raw }}</text>
      <text class="t-strong t-bad" x="12" y="96">失われるもの</text>
      <text class="t-bad" x="130" y="96">{{ c.lost }}</text>
      <text class="t-sub" x="12" y="126">書き直すと</text>
      <rect class="box good" x="12" y="138" width="656" height="44" rx="6" />
      <text class="t-good t-strong" x="28" y="160">{{ c.fix }}</text>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
