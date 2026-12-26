<script setup lang="ts">
// sql/04 全体像:WHERE は条件が TRUE の行だけを残す。NULL との比較は TRUE でも FALSE でもなく UNKNOWN になる
// 結果は samples/sql の customer に対して PostgreSQL 18 で実行した結果
import { computed, ref } from 'vue'

type C = 'ne' | 'eqnull' | 'isnull' | 'distinct'
const c = ref<C>('ne')
const rows = [
  { code: 'C001', email: 'aoba@example.com' }, { code: 'C002', email: null },
  { code: 'C003', email: 'minami@example.com' }, { code: 'C004', email: 'sakura@example.com' }
]
const label: Record<C, string> = {
  ne: "email <> 'aoba@example.com'",
  eqnull: 'email = NULL',
  isnull: 'email IS NULL',
  distinct: "email IS DISTINCT FROM 'aoba@example.com'"
}
type V = 'TRUE' | 'FALSE' | 'UNKNOWN'
const ev = (e: string | null): V => {
  switch (c.value) {
    case 'ne': return e === null ? 'UNKNOWN' : e !== 'aoba@example.com' ? 'TRUE' : 'FALSE'
    case 'eqnull': return 'UNKNOWN'
    case 'isnull': return e === null ? 'TRUE' : 'FALSE'
    default: return e !== 'aoba@example.com' ? 'TRUE' : 'FALSE'
  }
}
const n = computed(() => rows.filter(r => ev(r.email) === 'TRUE').length)
const cls = (v: V) => v === 'TRUE' ? 'good' : v === 'UNKNOWN' ? 'accent' : ''
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>WHERE</span>
      <div class="fx-seg" role="radiogroup" aria-label="WHERE の条件">
        <button v-for="k in (['ne', 'eqnull', 'isnull', 'distinct'] as C[])" :key="k" role="radio" :aria-checked="c === k" @click="c = k">{{ label[k] }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 220" role="img" aria-label="顧客 4 件の email と、選んだ条件の評価結果、結果に残るかどうか">
      <text class="t-sub" x="20" y="14">customer_code</text>
      <text class="t-sub" x="140" y="14">email</text>
      <text class="t-sub" x="360" y="14">条件の値</text>
      <text class="t-sub" x="520" y="14">結果に</text>
      <g v-for="(r, i) in rows" :key="r.code">
        <rect class="box" :class="cls(ev(r.email))" x="20" :y="26 + i * 40" width="640" height="32" rx="4" />
        <text class="t-mono" x="30" :y="42 + i * 40">{{ r.code }}</text>
        <text class="t-mono" :class="r.email ? '' : 't-accent'" x="140" :y="42 + i * 40">{{ r.email ?? 'NULL' }}</text>
        <text class="t-strong" :class="ev(r.email) === 'TRUE' ? 't-good' : ev(r.email) === 'UNKNOWN' ? 't-accent' : ''" x="360" :y="42 + i * 40">{{ ev(r.email) }}</text>
        <text :class="ev(r.email) === 'TRUE' ? 't-good' : ''" x="520" :y="42 + i * 40">{{ ev(r.email) === 'TRUE' ? '残る' : '残らない' }}</text>
      </g>
      <text class="t-strong" x="20" y="200">{{ n }} 行</text>
    </svg>
    <p class="fx-note">
      <template v-if="c === 'ne'">北斗物産(C002)は「青葉商事以外」なのに残らない。NULL との比較は UNKNOWN になり、WHERE は TRUE の行しか残さないため。</template>
      <template v-else-if="c === 'eqnull'">= NULL は、どの行でも UNKNOWN。エラーにならず、0 行が返るだけなので気づきにくい。</template>
      <template v-else-if="c === 'isnull'">NULL かどうかは IS NULL で調べる。結果は TRUE か FALSE のどちらかになる。</template>
      <template v-else>IS DISTINCT FROM は NULL も「違う値」として扱う。NULL の行も含めたいときに使う。</template>
    </p>
  </div>
</template>
