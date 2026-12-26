<script setup lang="ts">
// tx/01 全体像:途中で止まったときに残るもの。在庫 10 → 7 は samples/tx/01/no_transaction.out
import { computed, ref } from 'vue'

const cases = [
  { b: '最後までできた', tx: true, fail: false, stock: 7, order: true, c: 'good', n: '確定して初めて、2 つの変更が一緒に見えるようになる。' },
  { b: '途中で失敗(なし)', tx: false, fail: true, stock: 7, order: false, c: 'bad', n: '在庫だけが減った。3 個は、どこにも行っていないのに、数から消えている。' },
  { b: '途中で失敗(あり)', tx: true, fail: true, stock: 10, order: false, c: 'good', n: '在庫の変更も取り消された。受注していないので、在庫は 10 個。つじつまが合っている。' }
]
const n = ref(0)
const c = computed(() => cases[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>トランザクション</span>
      <div class="fx-seg" role="radiogroup" aria-label="起きたことと、トランザクションの有無">
        <button v-for="(x, i) in cases" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 192" role="img" aria-label="在庫を減らす、受注を登録する、の 2 つの処理と、DB に残る結果">
      <rect v-if="c.tx" class="box accent" x="10" y="8" width="430" height="86" rx="8" />
      <text v-if="c.tx" class="t-sub" x="24" y="22">ここからここまでを、1 つにする</text>
      <rect class="box" x="24" y="38" width="180" height="44" rx="6" />
      <text class="t-mid" x="114" y="60">在庫を 3 減らす</text>
      <path class="line" d="M208 60 H 236 m -7 -5 l 7 5 l -7 5" />
      <rect class="box" :class="c.fail ? 'bad' : ''" x="244" y="38" width="180" height="44" rx="6" />
      <text class="t-mid" :class="c.fail ? 't-bad' : ''" x="334" y="60">受注を登録する{{ c.fail ? ' ×' : '' }}</text>
      <path class="line" d="M446 60 H 482 m -7 -5 l 7 5 l -7 5" />
      <text class="t-strong" x="492" y="60">{{ c.fail ? (c.tx ? '全部取り消す' : '止まったまま') : '確定する' }}</text>
      <text class="t-strong" x="20" y="116">DB に残ったもの</text>
      <rect class="box" :class="c.c" x="20" y="132" width="310" height="48" rx="6" />
      <text :class="'t-' + c.c" x="36" y="156">在庫: {{ c.stock }} 個(はじめは 10 個)</text>
      <rect class="box" :class="c.c" x="350" y="132" width="310" height="48" rx="6" />
      <text :class="'t-' + c.c" x="366" y="156">受注: {{ c.order ? '3 個の受注がある' : '登録されていない' }}</text>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
