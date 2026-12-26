<script setup lang="ts">
// deps/02 全体像:更新の分け方。値は samples/deps/02/expected.txt
import { ref } from 'vue'

const opts = ['設定しない', '分ける']
const n = ref(0)
const rows = [
  { t: 'lib-log', v: '2.3.1 → 2.3.2', d: '脆弱性の修正', to: 'すぐ。1 つだけの PR', cls: 'bad', pr: 'PR 1' },
  { t: 'lib-json', v: '2.15.2 → 2.15.4', d: 'patch', to: 'まとめる', cls: 'accent', pr: 'PR 2' },
  { t: 'lib-csv', v: '1.9.0 → 1.10.0', d: 'minor', to: 'まとめる', cls: 'accent', pr: 'PR 2' },
  { t: 'lib-pdf', v: '3.0.4 → 3.0.5', d: 'patch', to: 'まとめる', cls: 'accent', pr: 'PR 2' },
  { t: 'lib-date', v: '3.1.0 → 3.1.1', d: '昨日出た', to: '何日か待つ', cls: '', pr: '来週' },
  { t: 'framework', v: '3.5.9 → 4.0.1', d: 'major', to: '計画に回す', cls: '', pr: '別に' }
]
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>Dependabot の設定</span>
      <div class="fx-seg" role="radiogroup" aria-label="Dependabot の設定">
        <button v-for="(x, i) in opts" :key="x" role="radio" :aria-checked="n === i" @click="n = i">{{ x }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 244" role="img" aria-label="6 つの更新と、それぞれの行き先">
      <g v-for="(r, i) in rows" :key="r.t">
        <rect class="box" :class="n === 1 ? r.cls || 'dash' : ''" x="12" :y="6 + i * 33" width="656" height="28" rx="4" />
        <text class="t-mono" x="26" :y="20 + i * 33">{{ r.t }}</text>
        <text class="t-mono t-sub" x="126" :y="20 + i * 33">{{ r.v }}</text>
        <text class="t-sub" x="286" :y="20 + i * 33">{{ r.d }}</text>
        <text v-if="n === 1" :class="r.cls ? 't-' + r.cls : 't-sub'" x="410" :y="20 + i * 33">{{ r.to }}</text>
        <text class="t-end t-strong" :class="n === 1 ? (r.cls ? 't-' + r.cls : 't-sub') : ''" x="654" :y="20 + i * 33">{{ n === 1 ? r.pr : `PR ${i + 1}` }}</text>
      </g>
      <text class="t-end t-strong" :class="n === 0 ? 't-bad' : 't-good'" x="668" y="226">今週見る PR: {{ n === 0 ? 6 : 2 }} 個</text>
    </svg>
    <p class="fx-note">{{ n === 0 ? '急ぐ lib-log が、ほかの 5 つに紛れている。部品が 50 個あれば、だれも見なくなる。' : '急ぐものは 1 つだけで見え、小さいものは 1 回で済む。大きいものは、予定に入れて行う。' }}</p>
  </div>
</template>
