<script setup lang="ts">
// java-modern/01 全体像:Stream は、終端操作が必要とした分だけ、1 件ずつ流れる
// 通る・止まるは samples/java-modern/01/Main.java の peek の出力(終端操作を変えて実行した結果)
import { computed, ref } from 'vue'

type T = 'none' | 'first' | 'list'
const t = ref<T>('first')
const names: Record<T, string> = { none: 'なし', first: 'findFirst()', list: 'toList()' }
// stop: どの段で止まるか(1 = 取消を除く、2 = 金額、3 = 最後まで届く)
const orders = [
  { id: 'A001', sub: '12,000', stop: 2 },
  { id: 'A002', sub: '80,000', stop: 3 },
  { id: 'A003', sub: '50,000 取消', stop: 1 },
  { id: 'A004', sub: '30,000', stop: 3 },
  { id: 'A005', sub: '5,000', stop: 2 }
]
const seen = (i: number) => t.value === 'list' || (t.value === 'first' && i <= 1)
const d = computed(() => ({
  none: { result: '(何も起きない)', note: '終端操作がないと、1 件も流れない。filter や map は「こう処理する」という予約で、書いただけでは動かない。' },
  first: { result: 'A002', note: 'A002 が最後まで届いた時点で終わる。A003 から後ろは、見られてもいない。' },
  list: { result: '[A002, A004]', note: '全件が流れる。それでも、1 件ずつ最後まで進む。段ごとにリストを作り直しているわけではない。' }
}[t.value]))
const stopX = [0, 262, 412, 540]
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>最後に付ける操作(終端操作)</span>
      <div class="fx-seg" role="radiogroup" aria-label="終端操作">
        <button v-for="n in (['none', 'first', 'list'] as T[])" :key="n" role="radio" :aria-checked="t === n" @click="t = n">{{ names[n] }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 284" role="img" aria-label="5 件の受注が、取消を除く段と金額の段をどこまで進むか">
      <text class="t-sub" x="20" y="14">受注</text>
      <text class="t-mono t-mid" x="262" y="14">filter(取消でない)</text>
      <text class="t-mono t-mid" x="412" y="14">filter(3万円以上)</text>
      <text class="t-mono t-mid" x="580" y="14">{{ t === 'none' ? '—' : names[t] }}</text>
      <line class="line dash" x1="262" x2="262" y1="28" y2="232" />
      <line class="line dash" x1="412" x2="412" y1="28" y2="232" />
      <g v-for="(o, i) in orders" :key="o.id" :opacity="seen(i) ? 1 : 0.45">
        <rect class="box" :class="seen(i) ? (o.stop === 3 ? 'good' : '') : ''" x="20" :y="32 + i * 40" width="160" height="32" rx="6" />
        <text class="t-mono" x="32" :y="48 + i * 40">{{ o.id }}</text>
        <text class="t-sub" x="72" :y="48 + i * 40">{{ o.sub }}</text>
        <template v-if="seen(i)">
          <path class="line" :class="o.stop === 3 ? 'good' : 'bad'" :d="`M184 ${48 + i * 40} H ${stopX[o.stop] - (o.stop === 3 ? 6 : 8)}`" />
          <path v-if="o.stop === 3" class="line good" :d="`M${stopX[3] - 12} ${43 + i * 40} l 6 5 l -6 5`" />
          <path v-else class="line bad" :d="`M${stopX[o.stop] - 6} ${42 + i * 40} l 12 12 m 0 -12 l -12 12`" />
          <text v-if="o.stop === 3" class="t-strong t-mid t-good" x="580" :y="48 + i * 40">{{ o.id }}</text>
        </template>
        <text v-else class="t-sub halo" x="192" :y="48 + i * 40">見ていない</text>
      </g>
      <rect class="box accent" x="20" y="244" width="640" height="34" rx="6" />
      <text class="t-strong" x="34" y="261">結果: {{ d.result }}</text>
    </svg>
    <p class="fx-note">{{ d.note }}</p>
  </div>
</template>
