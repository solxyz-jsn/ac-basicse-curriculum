<script setup lang="ts">
// sql/02:同数の行に順位を付けるとき、ROW_NUMBER / RANK / DENSE_RANK で結果が違う
// 値は samples/sql の lessons/02/rank.sql を実行した結果
import { computed, ref } from 'vue'

type F = 'ROW_NUMBER' | 'RANK' | 'DENSE_RANK'
const f = ref<F>('RANK')
const rows = [
  { p: 'P001', q: 12, ROW_NUMBER: 1, RANK: 1, DENSE_RANK: 1 },
  { p: 'P002', q: 8, ROW_NUMBER: 2, RANK: 2, DENSE_RANK: 2 },
  { p: 'P003', q: 8, ROW_NUMBER: 3, RANK: 2, DENSE_RANK: 2 },
  { p: 'P004', q: 1, ROW_NUMBER: 4, RANK: 4, DENSE_RANK: 3 }
]
const note: Record<F, string> = {
  ROW_NUMBER: '同数でも 1、2、3、4 と連番。P002 と P003 のどちらが 2 位になるかは決まらないので、ORDER BY に列を足して順を決める。',
  RANK: '同数は同じ順位。次の順位は人数分飛ぶ(2 位が 2 つなので、次は 4 位)。',
  DENSE_RANK: '同数は同じ順位。次の順位は飛ばない(2 位の次は 3 位)。'
}
const val = computed(() => rows.map(r => r[f.value]))
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>関数</span>
      <div class="fx-seg" role="radiogroup" aria-label="順位を付ける関数">
        <button v-for="k in (['ROW_NUMBER', 'RANK', 'DENSE_RANK'] as F[])" :key="k" role="radio" :aria-checked="f === k" @click="f = k">{{ k }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 190" role="img" aria-label="販売数量の多い順に並べた 4 商品と、選んだ関数で付く順位">
      <text class="t-sub" x="20" y="14">商品</text>
      <text class="t-sub" x="150" y="14">販売数量</text>
      <text class="t-sub t-end" x="660" y="14">{{ f }}() OVER (ORDER BY quantity DESC)</text>
      <g v-for="(r, i) in rows" :key="r.p">
        <rect class="box" :class="r.q === 8 ? 'accent' : ''" x="20" :y="26 + i * 40" width="420" height="32" rx="4" />
        <text class="t-mono" x="32" :y="42 + i * 40">{{ r.p }}</text>
        <rect class="box good" x="150" :y="32 + i * 40" :width="r.q * 22" height="20" rx="3" />
        <text class="t-mono" :x="158 + r.q * 22" :y="42 + i * 40">{{ r.q }}</text>
        <text class="t-strong t-accent" x="490" :y="42 + i * 40">{{ val[i] }} 位</text>
      </g>
    </svg>
    <p class="fx-note">{{ note[f] }}</p>
  </div>
</template>
