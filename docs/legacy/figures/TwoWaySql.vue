<script setup lang="ts">
// legacy/02 全体像:印の読み方。結果は samples/legacy/02/expected.txt
import { computed, ref } from 'vue'

const cases = [
  { b: 'なし', c: false, m: false, sql: 'FROM orders ORDER BY order_no', bind: '(なし)', n: '中の条件が 1 つもないので、BEGIN から END までが、WHERE ごと消える。' },
  { b: '顧客名', c: true, m: false, sql: 'WHERE customer LIKE ?', bind: '若松%', n: '見本の「青葉%」は使われない。画面の値が、? のところに入る。' },
  { b: '金額', c: false, m: true, sql: 'WHERE amount >= ?', bind: '50000', n: '先頭に残った AND は、自動で外れる。' },
  { b: '両方', c: true, m: true, sql: 'WHERE customer LIKE ? AND amount >= ?', bind: '若松%、50000', n: '両方の行が残る。' }
]
const n = ref(1)
const c = computed(() => cases[n.value])
const lines = computed(() => [
  { t: 'SELECT … FROM orders', on: true },
  { t: '/*BEGIN*/WHERE', on: c.value.c || c.value.m },
  { t: "  /*IF customer != null*/customer LIKE /*customer*/'青葉%'/*END*/", on: c.value.c },
  { t: '  /*IF minAmount != null*/AND amount >= /*minAmount*/10000/*END*/', on: c.value.m },
  { t: '/*END*/', on: c.value.c || c.value.m },
  { t: 'ORDER BY order_no', on: true }
])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>画面で入れた条件</span>
      <div class="fx-seg" role="radiogroup" aria-label="画面で入れた条件">
        <button v-for="(x, i) in cases" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 232" role="img" :aria-label="`条件が${c.b}のとき、動く SQL は ${c.sql}`">
      <text class="t-sub" x="12" y="14">SQL ファイル</text>
      <g v-for="(l, i) in lines" :key="i">
        <rect class="box" :class="l.on ? 'good' : 'dash'" x="12" :y="28 + i * 24" width="656" height="21" rx="3" />
        <text class="t-mono" :class="l.on ? '' : 't-sub'" style="white-space: pre; font-size: 12px" x="24" :y="39 + i * 24">{{ l.t }}</text>
        <text v-if="!l.on" class="t-end t-sub" style="font-size: 12px" x="656" :y="39 + i * 24">消える</text>
      </g>
      <text class="t-sub" x="12" y="194">実際に動く SQL</text>
      <text class="t-mono t-strong t-good" x="130" y="194">{{ c.sql }}</text>
      <text class="t-sub" x="12" y="218">? に入る値</text>
      <text class="t-mono t-accent" x="130" y="218">{{ c.bind }}</text>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
