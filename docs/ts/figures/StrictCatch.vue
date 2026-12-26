<script setup lang="ts">
// ts/04 全体像:設定ごとに見つかる誤り。結果は samples/ts/04/run.out
import { computed, ref } from 'vue'

const opts = ['strict なし', 'strict', 'strict + 3 つ']
const items = [
  { t: 'まだ出荷していないのに、日付を切り取る', c: 'o.shippedOn.slice(5)', at: 1 },
  { t: '引数が何か、分からない', c: 'sum(list)', at: 1 },
  { t: '0 件なのに、先頭を見る', c: 'orders[0].orderNo', at: 2 },
  { t: '何も返さない道がある', c: "if (…) return '売上'", at: 2 },
  { t: '使っていない変数', c: 'const old = …', at: 2 }
]
const n = ref(1)
const found = computed(() => items.filter((i) => i.at <= n.value).length)
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>設定</span>
      <div class="fx-seg" role="radiogroup" aria-label="設定">
        <button v-for="(x, i) in opts" :key="x" role="radio" :aria-checked="n === i" @click="n = i">{{ x }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 226" role="img" :aria-label="`5 つのうち ${found} つが見つかる`">
      <g v-for="(r, i) in items" :key="r.c">
        <rect class="box" :class="r.at <= n ? 'good' : 'bad'" x="12" :y="6 + i * 38" width="656" height="32" rx="4" />
        <text x="26" :y="22 + i * 38">{{ r.t }}</text>
        <text class="t-mono t-sub" x="336" :y="22 + i * 38">{{ r.c }}</text>
        <text class="t-end t-strong" :class="r.at <= n ? 't-good' : 't-bad'" x="654" :y="22 + i * 38">{{ r.at <= n ? '見つかる' : '黙っている' }}</text>
      </g>
      <text class="t-end t-strong" x="668" y="212">{{ found }} / 5</text>
    </svg>
    <p class="fx-note">{{ n === 0 ? '「型の誤りなし」と出る。調べていないだけで、正しいという意味ではない。' : n === 1 ? 'ないかもしれない値と、分からない引数が見つかる。しかし、0 件のときに止まる間違いは、まだ残っている。' : '0 件の画面で止まる間違いも見つかった。新しい案件なら、はじめからここに置く。' }}</p>
  </div>
</template>
