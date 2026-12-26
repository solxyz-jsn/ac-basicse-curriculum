<script setup lang="ts">
// java-modern/02 全体像:map は、値がなくなった段から後ろを飛ばし、最後の orElse に届く
// 結果は samples/java-modern/02/Main.java の出力
import { computed, ref } from 'vue'

type C = 'C01' | 'C02' | 'C03' | 'C99'
const c = ref<C>('C01')
const d = computed(() => ({
  C01: { v: ['得意先', '担当者', 'sato@…'], note: 'すべての段に値がある。orElse の値は使われない。' },
  C02: { v: ['得意先', '担当者', null], note: '担当者のメールが null。map は、null が返ると空の Optional に変える。' },
  C03: { v: ['得意先', null, null], note: '担当者が null なので、次の map(メール) は呼ばれない。呼ばれないから、NullPointerException も起きない。' },
  C99: { v: [null, null, null], note: '得意先が見つからない。最初から空のまま、最後まで進む。' }
}[c.value]))
const labels = ['find(id)', '.map(担当者)', '.map(メール)']
const state = (i: number) => d.value.v[i] ? 'good' : 'bad'
// 前の段が空なら、その段の処理は呼ばれない
const skipped = (i: number) => i > 0 && !d.value.v[i - 1]
const result = computed(() => d.value.v[2] ? 'sato@example.com' : '(宛先なし)')
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>得意先コード</span>
      <div class="fx-seg" role="radiogroup" aria-label="得意先コード">
        <button v-for="n in (['C01', 'C02', 'C03', 'C99'] as C[])" :key="n" role="radio" :aria-checked="c === n" @click="c = n">{{ n }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 176" role="img" aria-label="得意先の検索からメールアドレスまで、各段で値があるか空か">
      <g v-for="(l, i) in labels" :key="l">
        <text class="t-mono t-mid" :x="110 + i * 230" y="14">{{ l }}</text>
        <rect class="box" :class="[state(i)]" :x="30 + i * 230" y="28" width="160" height="56" rx="8" />
        <text class="t-strong t-mid" :class="d.v[i] ? 't-good' : 't-bad'" :x="110 + i * 230" y="48">{{ d.v[i] ?? '空' }}</text>
        <text class="t-sub t-mid" :x="110 + i * 230" y="69">{{ skipped(i) ? '呼ばれない' : d.v[i] ? '値がある' : 'ここで空になった' }}</text>
        <path v-if="i < 2" class="line" :class="d.v[i] ? 'good' : 'bad dash'" :d="`M${194 + i * 230} 56 h 60`" />
        <path v-if="i < 2" class="line" :class="d.v[i] ? 'good' : 'bad'" :d="`M${249 + i * 230} 51 l 6 5 l -6 5`" />
      </g>
      <path class="line" d="M570 88 V 122 m -5 -7 l 5 7 l 5 -7" />
      <text class="t-mono t-end" x="556" y="106">.orElse("(宛先なし)")</text>
      <rect class="box accent" x="410" y="126" width="250" height="38" rx="6" />
      <text class="t-strong t-mid" x="535" y="145">{{ result }}</text>
    </svg>
    <p class="fx-note">{{ d.note }}</p>
  </div>
</template>
