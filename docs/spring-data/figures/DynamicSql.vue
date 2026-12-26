<script setup lang="ts">
// spring-data/01 全体像:入れた条件と、出る SQL。すべて samples/spring-data/01/run.out の Preparing と Parameters
import { computed, ref } from 'vue'

const cases = [
  { b: '条件なし', f: ['', '', ''], w: [] as string[], p: '(なし)', c: 4 },
  { b: '日付だけ', f: ['', '2026-12-03 から', ''], w: ['WHERE order_date >= ?'], p: '2026-12-03', c: 2 },
  { b: '得意先と状態 2 つ', f: ['C01', '', '受付中、出荷済'], w: ['WHERE customer_code = ?', '  AND status IN (?, ?)'], p: 'C01, RECEIVED, SHIPPED', c: 2 }
]
const n = ref(1)
const c = computed(() => cases[n.value])
const labels = ['得意先', '受注日', '状態']
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>入れた条件</span>
      <div class="fx-seg" role="radiogroup" aria-label="検索の画面に入れた条件">
        <button v-for="(x, i) in cases" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 208" role="img" aria-label="検索の画面の入力と、組み立てられた SQL、渡した値、件数">
      <text class="t-sub" x="20" y="12">検索の画面</text>
      <g v-for="(l, i) in labels" :key="l">
        <text x="20" :y="42 + i * 42">{{ l }}</text>
        <rect class="box" :class="c.f[i] ? 'accent' : ''" x="76" :y="26 + i * 42" width="160" height="32" rx="5" />
        <text :class="c.f[i] ? 't-accent' : 't-sub'" x="88" :y="42 + i * 42">{{ c.f[i] || '(空)' }}</text>
      </g>
      <path class="line" d="M244 84 H 278 m -8 -6 l 8 6 l -8 6" />
      <text class="t-sub" x="288" y="12">発行される SQL</text>
      <rect class="box" x="288" y="24" width="372" height="122" rx="6" />
      <text class="t-mono" x="302" y="44">SELECT … FROM orders</text>
      <text v-for="(l, i) in c.w" :key="l" class="t-mono t-accent" style="white-space: pre" x="302" :y="70 + i * 24">{{ l }}</text>
      <text class="t-mono" x="302" :y="70 + c.w.length * 24">ORDER BY order_no</text>
      <text class="t-sub" x="288" y="164">? に入る値</text>
      <text class="t-mono" x="372" y="164">{{ c.p }}</text>
      <text class="t-sub" x="288" y="192">結果</text>
      <text class="t-strong" x="372" y="192">{{ c.c }} 件</text>
    </svg>
    <p class="fx-note">{{ n === 0 ? '条件が 1 つもないので、WHERE ごと消えた。' : n === 1 ? '1 つ目の条件になったので、先頭の AND が取り除かれた。' : '状態は 2 つなので、? も 2 つになった。' }} 値は SQL の文字に混ぜず、? の場所に、別に送る。</p>
  </div>
</template>
