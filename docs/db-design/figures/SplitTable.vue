<script setup lang="ts">
// db-design/01 全体像:同じ操作で触るマス。samples/db-design/01 の 4 行(A001 が 2 行、A002、A003)
import { computed, ref } from 'vue'

const ops = [
  { b: '社名を直す', flat: [[0, 2], [1, 2], [3, 2]], norm: 'C01', f: '3 か所。1 つでも漏れると、社名が 2 つになる', g: '1 か所。ほかの行は触らない' },
  { b: '受注 A003 を消す', flat: [[3, 0], [3, 1], [3, 2], [3, 3]], norm: 'A003', f: '「はさみ」が、会社の商品から消える', g: '受注と明細だけが消え、商品は残る' },
  { b: '商品「封筒」を足す', flat: [[4, 0], [4, 1], [4, 2], [4, 3]], norm: 'P004', f: '受注番号と得意先が、空の行になる', g: '商品の表に、1 行足すだけ' }
]
const rows = [['A001', 'C01', '青葉商事', 'ノート'], ['A001', 'C01', '青葉商事', 'ペン'], ['A002', 'C02', '若松工業', 'ノート'], ['A003', 'C01', '青葉商事', 'はさみ']]
const n = ref(0)
const o = computed(() => ops[n.value])
const flatRows = computed(() => n.value === 2 ? [...rows, ['(空)', '(空)', '(空)', '封筒']] : rows)
const hit = (r: number, c: number) => o.value.flat.some(([y, x]) => y === r && x === c)
const tables = computed(() => [
  { t: '得意先', x: 360, y: 22, w: 140, r: ['C01 青葉商事', 'C02 若松工業'] },
  { t: '受注', x: 520, y: 22, w: 140, r: ['A001 → C01', 'A002 → C02', 'A003 → C01'] },
  { t: '商品', x: 360, y: 112, w: 140, r: ['P001 ノート', 'P002 ペン', 'P003 はさみ', ...(n.value === 2 ? ['P004 封筒'] : [])] },
  { t: '明細', x: 520, y: 132, w: 140, r: ['A001-1 → P001', 'A001-2 → P002', 'A002-1 → P001', 'A003-1 → P003'] }
])
const on = (s: string) => s.startsWith(o.value.norm)
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>操作</span>
      <div class="fx-seg" role="radiogroup" aria-label="表への操作">
        <button v-for="(x, i) in ops" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 268" role="img" aria-label="1 つにまとめた表と、4 つに分けた表で、操作のときに触るマス">
      <text class="t-strong" x="20" y="12">1 つにまとめた表</text>
      <g v-for="(r, i) in flatRows" :key="i">
        <g v-for="(v, j) in r" :key="j">
          <rect class="box" :class="hit(i, j) ? 'bad' : ''" :x="20 + [0, 58, 106, 196][j]" :y="26 + i * 30" :width="[54, 44, 86, 72][j]" height="26" rx="3" />
          <text class="t-mid" :class="hit(i, j) ? 't-bad' : ''" :x="20 + [0, 58, 106, 196][j] + [54, 44, 86, 72][j] / 2" :y="39 + i * 30">{{ v }}</text>
        </g>
      </g>
      <g v-for="t in tables" :key="t.t">
        <text class="t-strong" :x="t.x" :y="t.y - 10">{{ t.t }}</text>
        <rect class="box" :x="t.x" :y="t.y" :width="t.w" :height="t.r.length * 20 + 8" rx="4" />
        <g v-for="(r, i) in t.r" :key="r">
          <rect v-if="on(r)" class="box good" :x="t.x + 3" :y="t.y + 4 + i * 20" :width="t.w - 6" height="20" rx="3" />
          <text :class="on(r) ? 't-good' : 't-sub'" :x="t.x + 12" :y="t.y + 14 + i * 20">{{ r }}</text>
        </g>
      </g>
      <text class="t-bad" x="20" y="240">{{ o.f }}</text>
      <text class="t-good" x="360" y="240">{{ o.g }}</text>
    </svg>
    <p class="fx-note">右の表では、1 つの事実が 1 か所にしか書かれていない。だから、直す場所も 1 か所で済む。</p>
  </div>
</template>
