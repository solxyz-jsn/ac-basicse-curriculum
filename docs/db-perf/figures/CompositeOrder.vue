<script setup lang="ts">
// db-perf/02 全体像:得意先 100 の新しい受注 10 件。ブロック数は samples/db-perf/02/composite.out(逆順の 207 は、列を入れ替えて動かした値)
// 並びの例の日付は、仕組みを示すためのもの
import { computed, ref } from 'vue'

const cases = [
  { b: '受注日時', blocks: 606, c: 'bad', rows: ['01-15  得意先 4320', '01-15  得意先 2401', '01-15  得意先 482', '01-14  得意先 100', '01-14  得意先 3563'], hit: [3], all: true, n: '新しい順には並んでいるが、得意先 100 がいつ出てくるか分からない。10 件そろうまでに、ほかの得意先を 49,770 件読んで捨てた。' },
  { b: '得意先', blocks: 42, c: 'accent', rows: ['得意先 99', '得意先 100  → 40 件ぶん', '得意先 100', '得意先 100', '得意先 101'], hit: [1, 2, 3], all: false, n: '得意先 100 の 40 件はすぐに見つかる。ただし、日時の順ではないので、40 件を全部読んでから並べ替え、10 件を残す。受注の多い得意先ほど遅い。' },
  { b: '得意先, 受注日時', blocks: 13, c: 'good', rows: ['得意先 100  01-14', '得意先 100  12-18', '得意先 100  11-20', '得意先 100  10-23', '得意先 101  01-15'], hit: [0, 1, 2, 3], all: false, n: '得意先でまとまり、その中が日時の順。新しいほうから 10 件読んだら終わり。並べ替えもなく、得意先の受注が増えても変わらない。' },
  { b: '受注日時, 得意先', blocks: 207, c: 'bad', rows: ['01-15  得意先 4320', '01-15  得意先 2401', '01-15  得意先 482', '01-14  得意先 100', '01-14  得意先 3563'], hit: [3], all: true, n: '同じ 2 つの列でも、順番が逆だと、日時の順に索引の中を探し続けることになる。列の順番が、索引の働きを決める。' }
]
const n = ref(2)
const c = computed(() => cases[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>索引の列</span>
      <div class="fx-seg" role="radiogroup" aria-label="索引の列の組み合わせ">
        <button v-for="(x, i) in cases" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 192" role="img" aria-label="索引の中の並びと、得意先 100 の行の場所">
      <text class="t-sub" x="16" y="14">索引の中の並び(新しい側から読む)</text>
      <g v-for="(r, i) in c.rows" :key="i">
        <rect class="box" :class="c.hit.includes(i) ? c.c === 'bad' ? 'accent' : c.c : ''" x="16" :y="28 + i * 32" width="260" height="26" rx="5" />
        <text class="t-mono" x="30" :y="41 + i * 32">{{ r }}</text>
      </g>
      <text class="t-sub" x="310" y="14">10 件を出すまでに読むブロック</text>
      <g v-for="(x, i) in cases" :key="x.b">
        <text class="t-sub" :class="n === i ? 't-accent' : ''" x="310" :y="46 + i * 36">{{ x.b }}</text>
        <rect class="box" :class="n === i ? x.c : ''" x="424" :y="34 + i * 36" :width="Math.max(4, x.blocks * 0.32)" height="24" rx="3" />
        <text class="t-strong" :x="432 + Math.max(4, x.blocks * 0.32)" :y="46 + i * 36">{{ x.blocks }}</text>
      </g>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
