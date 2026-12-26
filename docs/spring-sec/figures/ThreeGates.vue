<script setup lang="ts">
// spring-sec/02 全体像:3 つの関門。番号は samples/spring-sec/02/roles.out
import { computed, ref } from 'vue'

const gates = [
  { t: 'URL', s: 'この URL を、この役割が' },
  { t: '処理', s: 'この処理を、この役割が' },
  { t: 'データ', s: 'この受注は、この人のものか' }
]
const acts = [
  { b: '自分の受注を見る', u: '佐藤(担当者)  GET /orders/A001', stop: 3, r: '200', n: '3 つとも通った。' },
  { b: '他人の受注を見る', u: '佐藤(担当者)  GET /orders/A002', stop: 2, r: '404', n: '担当者は受注を見てよいので、URL では止まらない。A002 が田中さんのものだと分かるのは、データを読んだとき。' },
  { b: '承認を直接呼ぶ', u: '佐藤(担当者)  POST /orders/A001/approval', stop: 0, r: '403', n: 'URL で止まった。もし URL の設定を間違えても、次の「処理」で止まる。' },
  { b: '設定にない URL', u: '鈴木(課長)  GET /reports/sales', stop: 0, r: '403', n: '書き忘れた URL は、だれも使えない。公開されてしまうより、ずっとよい。' }
]
const n = ref(1)
const a = computed(() => acts[n.value])
const ok = computed(() => a.value.stop === 3)
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>すること</span>
      <div class="fx-seg" role="radiogroup" aria-label="利用者がすること">
        <button v-for="(x, i) in acts" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 176" role="img" aria-label="URL、処理、データの 3 つの関門と、止まった場所">
      <text class="t-mono" style="white-space: pre" x="20" y="14">{{ a.u }}</text>
      <g v-for="(g, i) in gates" :key="g.t">
        <rect class="box" :class="i < a.stop ? 'good' : i === a.stop ? 'bad' : ''" :opacity="i > a.stop ? 0.4 : 1" :x="20 + i * 200" y="34" width="168" height="76" rx="8" />
        <text class="t-strong t-mid" :class="i < a.stop ? 't-good' : i === a.stop ? 't-bad' : ''" :opacity="i > a.stop ? 0.5 : 1" :x="104 + i * 200" y="58">{{ g.t }}{{ i < a.stop ? ' ○' : i === a.stop ? ' ×' : '' }}</text>
        <text class="t-sub t-mid" :opacity="i > a.stop ? 0.5 : 1" :x="104 + i * 200" y="86">{{ g.s }}</text>
        <path class="line" :class="i < a.stop ? 'good' : 'dash'" :d="`M${192 + i * 200} 72 H ${214 + i * 200} m -6 -5 l 6 5 l -6 5`" />
      </g>
      <text class="t-mid" :class="ok ? 't-good' : 't-sub'" x="642" y="72">返す</text>
      <rect class="box" :class="ok ? 'good' : 'bad'" x="20" y="128" width="640" height="40" rx="6" />
      <text class="t-strong" :class="ok ? 't-good' : 't-bad'" x="36" y="148">{{ a.r }} {{ ok ? '受注が見える' : `「${gates[a.stop].t}」で止まった` }}</text>
    </svg>
    <p class="fx-note">{{ a.n }}</p>
  </div>
</template>
