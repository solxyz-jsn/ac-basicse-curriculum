<script setup lang="ts">
// js/02:fetch が例外にするのは、返事が来なかったときだけ
// 結果は samples/js/02/check.out の「fetch が失敗と見なすもの」
import { computed, ref } from 'vue'

const cases = [
  { b: '200', ok: 'true', next: true, note: 'ふつうに続きが動く。' },
  { b: '404', ok: 'false', next: true, note: '返事は来ているので、例外にならない。自分で response.ok を調べないと、続きがそのまま動く。' },
  { b: '500', ok: 'false', next: true, note: 'サーバーの障害でも、例外にならない。調べずに json() を使うと、エラーの内容を受注の一覧として扱ってしまう。' },
  { b: 'つながらない', ok: '', next: false, note: '返事そのものがないときだけ、例外(TypeError)になる。' }
]
const n = ref(2)
const c = computed(() => cases[n.value])
const color = computed(() => n.value === 0 ? 'good' : 'bad')
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>サーバーの返事</span>
      <div class="fx-seg" role="radiogroup" aria-label="サーバーの返事">
        <button v-for="(x, i) in cases" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 146" role="img" aria-label="サーバーの返事によって、await fetch の次の行と catch のどちらへ進むか">
      <rect class="box" x="20" y="50" width="170" height="44" rx="6" />
      <text class="t-mono t-mid" x="105" y="72">await fetch(url)</text>
      <path class="line" :class="c.next ? color : 'dash'" :opacity="c.next ? 1 : 0.4" d="M194 64 L 284 34 m -8 -2 l 8 2 l -5 7" />
      <path class="line" :class="c.next ? 'dash' : 'bad'" :opacity="c.next ? 0.4 : 1" d="M194 80 L 284 110 m -5 -7 l 5 7 l -8 2" />
      <rect class="box" :class="c.next ? color : ''" :opacity="c.next ? 1 : 0.5" x="290" y="10" width="370" height="48" rx="6" />
      <text class="t-strong" x="304" y="26">次の行へ進む(成功扱い)</text>
      <text class="t-mono" x="304" y="46">{{ c.next ? `response.ok は ${c.ok}` : '—' }}</text>
      <rect class="box" :class="c.next ? '' : 'bad'" :opacity="c.next ? 0.5 : 1" x="290" y="86" width="370" height="48" rx="6" />
      <text class="t-strong" x="304" y="102">catch へ進む(例外)</text>
      <text class="t-mono" x="304" y="122">{{ c.next ? '—' : 'TypeError' }}</text>
    </svg>
    <p class="fx-note">{{ c.note }}</p>
  </div>
</template>
