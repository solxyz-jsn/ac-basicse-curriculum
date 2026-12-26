<script setup lang="ts">
// sql/03 全体像:UPDATE は WHERE に合う行をすべて書き換える。条件しだいで、意図しない行まで変わる
// 件数は samples/sql の orders に対して実行した結果(UPDATE 1 / 2 / 7)
import { computed, ref } from 'vue'

type W = 'pk' | 'null' | 'none'
const w = ref<W>('pk')
const orders = [
  { no: 'O001', st: '出荷済', sd: '2025-01-12' }, { no: 'O002', st: '出荷済', sd: '2025-02-05' },
  { no: 'O003', st: '出荷済', sd: '2025-02-18' }, { no: 'O004', st: '受付', sd: null },
  { no: 'O005', st: '取消', sd: null }, { no: 'O006', st: '出荷済', sd: '2025-04-02' },
  { no: 'O007', st: '出荷済', sd: '2025-03-15' }
]
const label: Record<W, string> = { pk: "WHERE order_no = 'O004'", null: 'WHERE shipped_date IS NULL', none: '(WHERE なし)' }
const hit = (o: typeof orders[number]) => w.value === 'pk' ? o.no === 'O004' : w.value === 'null' ? o.sd === null : true
const count = computed(() => orders.filter(hit).length)
// 意図したのは O004 だけ。それ以外が変わったら事故
const bad = (o: typeof orders[number]) => hit(o) && o.no !== 'O004'
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>WHERE の条件</span>
      <div class="fx-seg" role="radiogroup" aria-label="WHERE の条件">
        <button v-for="k in (['pk', 'null', 'none'] as W[])" :key="k" role="radio" :aria-checked="w === k" @click="w = k">{{ label[k] }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 300" role="img" aria-label="orders の 7 行のうち、選んだ WHERE で書き換わる行と、更新件数">
      <text class="t-mono" x="20" y="14">UPDATE orders SET status = '出荷済', shipped_date = '2025-03-03' …</text>
      <text class="t-sub" x="20" y="40">order_no</text>
      <text class="t-sub" x="120" y="40">status(更新前 → 後)</text>
      <text class="t-sub" x="360" y="40">shipped_date(更新前 → 後)</text>
      <g v-for="(o, i) in orders" :key="o.no">
        <rect class="box" :class="bad(o) ? 'bad' : hit(o) ? 'good' : ''" x="20" :y="50 + i * 30" width="640" height="26" rx="4" />
        <text class="t-mono" x="30" :y="63 + i * 30">{{ o.no }}</text>
        <text class="t-mono" x="120" :y="63 + i * 30">{{ o.st }}{{ hit(o) && o.st !== '出荷済' ? ' → 出荷済' : '' }}</text>
        <text class="t-mono" x="360" :y="63 + i * 30">{{ o.sd ?? 'NULL' }}{{ hit(o) ? ' → 2025-03-03' : '' }}</text>
      </g>
      <text class="t-strong" :class="count === 1 ? 't-good' : 't-bad'" x="20" y="282">UPDATE {{ count }}</text>
    </svg>
    <p class="fx-note">
      <template v-if="w === 'pk'">主キーで 1 行に絞っている。更新したかったのは O004 だけなので、結果は UPDATE 1。</template>
      <template v-else-if="w === 'null'">「未出荷」のつもりの条件が、取消の O005 にも当たる。取消の受注が出荷済になる。</template>
      <template v-else>WHERE を書き忘れると全件が変わる。出荷日もすべて 2025-03-03 に上書きされ、元の値は戻せない。</template>
    </p>
  </div>
</template>
