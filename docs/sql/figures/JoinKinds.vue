<script setup lang="ts">
// sql/01 全体像:customer と orders を結合したとき、INNER JOIN と LEFT JOIN で残る行の違い
// 行は samples/sql の db/02_data.sql を PostgreSQL 18 で結合した結果
import { computed, ref } from 'vue'

type K = 'inner' | 'left'
const k = ref<K>('inner')
const customers = [
  { code: 'C001', name: '青葉商事' }, { code: 'C002', name: '北斗物産' },
  { code: 'C003', name: '南風工業' }, { code: 'C004', name: '桜電機' }
]
const orders = [
  { no: 'O001', cust: 'C001' }, { no: 'O002', cust: 'C001' }, { no: 'O003', cust: 'C002' },
  { no: 'O004', cust: 'C003' }, { no: 'O005', cust: 'C001' }, { no: 'O006', cust: 'C002' },
  { no: 'O007', cust: null }
]
const cy = (code: string) => 40 + customers.findIndex(c => c.code === code) * 56
const oy = (i: number) => 28 + i * 30
const rows = computed(() => {
  const r: { cust: string, no: string | null }[] = []
  for (const c of customers) {
    const os = orders.filter(o => o.cust === c.code)
    if (os.length) os.forEach(o => r.push({ cust: c.code, no: o.no }))
    else if (k.value === 'left') r.push({ cust: c.code, no: null })
  }
  return r
})
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>結合の種類</span>
      <div class="fx-seg" role="radiogroup" aria-label="結合の種類">
        <button role="radio" :aria-checked="k === 'inner'" @click="k = 'inner'">INNER JOIN</button>
        <button role="radio" :aria-checked="k === 'left'" @click="k = 'left'">LEFT JOIN</button>
      </div>
      <code>customer c {{ k === 'inner' ? 'JOIN' : 'LEFT JOIN' }} orders o ON o.customer_code = c.customer_code</code>
    </div>
    <svg class="fx" viewBox="0 0 680 250" role="img" aria-label="顧客 4 件と受注 7 件の対応と、結合した結果の行">
      <text class="t-sub" x="20" y="14">customer</text>
      <text class="t-sub" x="250" y="14">orders</text>
      <g v-for="(o, i) in orders" :key="o.no">
        <path v-if="o.cust" class="line" :d="`M150 ${cy(o.cust)} C 200 ${cy(o.cust)}, 200 ${oy(i)}, 250 ${oy(i)}`" />
        <rect class="box" :class="o.cust ? '' : 'bad'" x="250" :y="oy(i) - 12" width="120" height="24" rx="4" />
        <text class="t-mono" x="260" :y="oy(i)">{{ o.no }} → {{ o.cust ?? 'NULL' }}</text>
      </g>
      <g v-for="c in customers" :key="c.code">
        <rect class="box" :class="c.code === 'C004' ? (k === 'left' ? 'accent' : 'bad') : ''" x="20" :y="cy(c.code) - 18" width="130" height="36" rx="6" />
        <text class="t-mono" x="30" :y="cy(c.code)">{{ c.code }}</text>
        <text class="t-sub" x="76" :y="cy(c.code)">{{ c.name }}</text>
      </g>
      <text class="t-sub t-bad" x="250" y="238">O007 は店頭販売:customer_code が NULL</text>

      <text class="t-sub" x="440" y="14">結果 {{ rows.length }} 行</text>
      <g v-for="(r, i) in rows" :key="r.cust + (r.no ?? '-')">
        <rect class="box" :class="r.no ? 'good' : 'accent'" x="440" :y="oy(i) - 12" width="220" height="24" rx="4" />
        <text class="t-mono" x="450" :y="oy(i)">{{ r.cust }} | {{ r.no ?? 'NULL(受注なし)' }}</text>
      </g>
    </svg>
    <p class="fx-note">
      <template v-if="k === 'inner'">INNER JOIN は相手が見つかった行だけを残す。受注のない桜電機(C004)は結果から消える。</template>
      <template v-else>LEFT JOIN は左の表(customer)の行をすべて残し、相手がなければ orders の列を NULL にする。桜電機が「受注なし」で残る。</template>
      顧客が NULL の O007 は、customer の行と対応しないので、どちらでも結果に出ない。
    </p>
  </div>
</template>
