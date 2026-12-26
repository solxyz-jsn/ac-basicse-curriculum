<script setup lang="ts">
// sql/02 全体像:GROUP BY は行をまとめて 1 行にし、ウィンドウ関数は行を残したまま集計した値を横に足す
// 値は samples/sql の lessons/02/running_total.sql を実行した結果
import { computed, ref } from 'vue'

type M = 'group' | 'window'
const m = ref<M>('window')
const monthly = [
  { c: 'C001', m: '2025-01', a: 12000, run: 12000 },
  { c: 'C001', m: '2025-02', a: 5400, run: 17400 },
  { c: 'C002', m: '2025-02', a: 38500, run: 38500 },
  { c: 'C002', m: '2025-03', a: 8400, run: 46900 },
  { c: 'C003', m: '2025-02', a: 2400, run: 2400 }
]
const grouped = [{ c: 'C001', a: 17400, from: [0, 1] }, { c: 'C002', a: 46900, from: [2, 3] }, { c: 'C003', a: 2400, from: [4] }]
const fmt = (n: number) => n.toLocaleString()
const part = (c: string) => c === 'C002' ? 'accent' : ''
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>集計のしかた</span>
      <div class="fx-seg" role="radiogroup" aria-label="集計のしかた">
        <button role="radio" :aria-checked="m === 'group'" @click="m = 'group'">GROUP BY</button>
        <button role="radio" :aria-checked="m === 'window'" @click="m = 'window'">ウィンドウ関数</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 230" role="img" aria-label="顧客別・月別の売上 5 行を、GROUP BY またはウィンドウ関数で集計した結果">
      <text class="t-sub" x="20" y="14">元の行(顧客別・月別の売上)</text>
      <g v-for="(r, i) in monthly" :key="i">
        <rect class="box" :class="part(r.c)" x="20" :y="26 + i * 34" width="250" height="28" rx="4" />
        <text class="t-mono" x="30" :y="40 + i * 34">{{ r.c }}  {{ r.m }}</text>
        <text class="t-mono t-end" x="260" :y="40 + i * 34">{{ fmt(r.a) }}</text>
      </g>
      <text class="t-mono" x="20" y="214">{{ m === 'group' ? 'SUM(amount) … GROUP BY customer_code' : 'SUM(amount) OVER (PARTITION BY customer_code ORDER BY month)' }}</text>

      <template v-if="m === 'group'">
        <text class="t-sub" x="380" y="14">結果 3 行(行がまとまる)</text>
        <g v-for="(g, i) in grouped" :key="g.c">
          <path v-for="f in g.from" :key="f" class="line" :d="`M270 ${40 + f * 34} C 320 ${40 + f * 34}, 330 ${58 + i * 52}, 380 ${58 + i * 52}`" />
          <rect class="box good" :class="part(g.c)" x="380" :y="40 + i * 52" width="280" height="36" rx="4" />
          <text class="t-mono" x="392" :y="58 + i * 52">{{ g.c }}</text>
          <text class="t-mono t-end" x="648" :y="58 + i * 52">{{ fmt(g.a) }}</text>
        </g>
      </template>
      <template v-else>
        <text class="t-sub" x="380" y="14">結果 5 行(行はそのまま、累計の列が増える)</text>
        <g v-for="(r, i) in monthly" :key="'w' + i">
          <path class="line" :d="`M270 ${40 + i * 34} L380 ${40 + i * 34}`" />
          <rect class="box good" :class="part(r.c)" x="380" :y="26 + i * 34" width="280" height="28" rx="4" />
          <text class="t-mono" x="392" :y="40 + i * 34">{{ r.c }}  {{ r.m }}</text>
          <text class="t-mono t-end" x="648" :y="40 + i * 34">累計 {{ fmt(r.run) }}</text>
        </g>
      </template>
    </svg>
    <p class="fx-note">
      <template v-if="m === 'group'">GROUP BY は、同じ顧客の行を 1 行にまとめる。月ごとの値は結果に残らない。</template>
      <template v-else>ウィンドウ関数は行を減らさない。同じ顧客(PARTITION BY)の中で、月の順(ORDER BY)に足した値を各行に付ける。青い行が C002 の区切り(パーティション)。</template>
    </p>
  </div>
</template>
