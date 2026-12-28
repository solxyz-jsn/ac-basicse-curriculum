<script setup lang="ts">
// iac/04 全体像:samples/iac/04 の update.out、rename.out
import { computed, ref } from 'vue'

const cases = [
  { b: '容量を増やす', d: '- size_gb = 100\n+ size_gb = 200', s: '~', t: '中身だけを変える', p: '0 to add, 1 to change, 0 to destroy', data: '残る', c: 'good', n: '動いているものを、そのまま変える。ただし、本物の DB では、変える間に遅くなったり、再起動したりするものがある。' },
  { b: '暗号化を有効にする', d: '- encrypted=false\n+ encrypted=true', s: '-/+', t: '消して、作り直す', p: '1 to add, 0 to change, 1 to destroy', data: '消える', c: 'bad', n: 'コードの差は、容量を増やすときと同じ 1 行。計画を見なければ、作り直しだと分からない。' },
  { b: 'コードの中の名前を変える', d: '- "orders_db"\n+ "main_db"', s: '- と +', t: '古い名前を消し、新しい名前で作る', p: '1 to add, 0 to change, 1 to destroy', data: '消える', c: 'bad', n: 'Java なら安全な名前の変更が、ここでは DB を消す。moved を書くと、0 to add, 0 to change, 0 to destroy になる。' }
]
const n = ref(1)
const c = computed(() => cases[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>1 行の変更</span>
      <div class="fx-seg" role="radiogroup" aria-label="コードの変更">
        <button v-for="(k, i) in cases" :key="k.b" role="radio" :aria-checked="n === i" @click="n = i">{{ k.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 140" role="img" aria-label="コードの 1 行の変更と、計画に出る結果">
      <rect class="box" x="16" y="16" width="200" height="110" rx="8" />
      <text class="t-strong" x="30" y="38">コードの差</text>
      <text v-for="(l, i) in c.d.split('\n')" :key="l" class="t-mono" :class="i ? 't-good' : 't-bad'" x="30" :y="68 + i * 24">{{ l }}</text>
      <path class="line" d="M224 71 H 258 m -7 -5 l 7 5 l -7 5" />
      <rect class="box" :class="c.c" x="266" y="16" width="398" height="110" rx="8" />
      <text class="t-mono t-strong" x="280" y="38">{{ c.s }}</text>
      <text class="t-strong" x="342" y="38">{{ c.t }}</text>
      <text class="t-mono" x="280" y="68">{{ c.p }}</text>
      <text class="t-strong" :class="'t-' + c.c" x="280" y="100">DB の中のデータは{{ c.data }}</text>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
