<script setup lang="ts">
// java-modern/04 全体像:break のない case は次の case に落ちる。矢印は落ちない
// 結果は samples/java-modern/04/Main.java の出力
import { computed, ref } from 'vue'

type C = '10' | '20' | '30'
const c = ref<C>('20')
const rows = [
  { c: '10', l: '受付', b: true },
  { c: '20', l: '出荷準備', b: false },
  { c: '30', l: '出荷済', b: true }
]
const start = computed(() => rows.findIndex(r => r.c === c.value))
const runs = (i: number) => i === start.value || (i > start.value && rows.slice(start.value, i).every(r => !r.b))
const old = computed(() => c.value === '20' ? '出荷済' : rows[start.value].l)
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>状態コード</span>
      <div class="fx-seg" role="radiogroup" aria-label="状態コード">
        <button v-for="n in (['10', '20', '30'] as C[])" :key="n" role="radio" :aria-checked="c === n" @click="c = n">{{ n }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 262" role="img" aria-label="選んだ状態コードで、switch 文と switch 式のどの行が動くか">
      <text class="t-strong" x="20" y="14">switch 文</text>
      <text class="t-strong" x="360" y="14">switch 式</text>
      <g v-for="(r, i) in rows" :key="r.c">
        <rect class="box" :class="runs(i) ? (i === start ? 'accent' : 'bad') : ''" :opacity="runs(i) ? 1 : 0.5" x="20" :y="28 + i * 60" width="300" height="48" rx="6" />
        <text class="t-mono" x="32" :y="43 + i * 60">case "{{ r.c }}": label = "{{ r.l }}";</text>
        <text class="t-mono" :class="r.b ? '' : 't-bad'" x="32" :y="62 + i * 60">{{ r.b ? 'break;' : '(break の書き忘れ)' }}</text>
        <rect class="box" :class="i === start ? 'good' : ''" :opacity="i === start ? 1 : 0.5" x="360" :y="28 + i * 60" width="300" height="48" rx="6" />
        <text class="t-mono" x="372" :y="52 + i * 60">case "{{ r.c }}" -> "{{ r.l }}";</text>
      </g>
      <path v-if="c === '20'" class="line bad" d="M300 120 V 160 m -5 -7 l 5 7 l 5 -7" />
      <rect class="box" :class="c === '20' ? 'bad' : 'good'" x="20" y="214" width="300" height="40" rx="6" />
      <text class="t-strong" :class="c === '20' ? 't-bad' : 't-good'" x="34" y="234">結果: {{ old }}</text>
      <rect class="box good" x="360" y="214" width="300" height="40" rx="6" />
      <text class="t-strong t-good" x="374" y="234">結果: {{ rows[start].l }}</text>
    </svg>
    <p class="fx-note">{{ c === '20' ? '出荷準備の受注が「出荷済」と表示される。break がないので次の case も動き、値が上書きされた。コンパイルエラーにはならない。' : 'このコードでは、どちらも同じ結果になる。20 だけで起きるので、テストで 20 を試さないと見逃す。' }}</p>
  </div>
</template>
