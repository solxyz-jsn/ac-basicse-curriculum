<script setup lang="ts">
// ts/01 全体像:3 つの呼び方の結果。値は samples/ts/01/run.out
import { computed, ref } from 'vue'

const cases = [
  { b: '正しい', call: "{ price: 1000, qty: 2, shipping: 500 }", js: '2500', ok: true, ts: '誤りなし', n: '1000 × 2 + 500。どちらも同じ結果になる。' },
  { b: '文字が混ざる', call: "{ price: 1000, qty: 2, shipping: '500' }", js: '2000500', ok: false, ts: "'string' は 'number' に入れられない", n: '2000 の後ろに、文字の 500 が付いた。数字に見えるので、請求書に載るまで気づかないことがある。' },
  { b: '名前が違う', call: '{ price: 1000, quantity: 2, shipping: 500 }', js: 'NaN', ok: false, ts: "'quantity' は Order にない", n: 'qty がないので undefined。掛けると NaN(数ではない)になり、画面にそのまま出る。' }
]
const n = ref(1)
const c = computed(() => cases[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>呼び方</span>
      <div class="fx-seg" role="radiogroup" aria-label="呼び方">
        <button v-for="(x, i) in cases" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 214" role="img" aria-label="JavaScript と TypeScript で、書く、調べる、動かす、の流れと、間違いに気づく所">
      <text class="t-mono" x="12" y="14">total({{ c.call }})</text>
      <g v-for="(t, i) in ['書く', '調べる', '利用者の画面']" :key="t">
        <text class="t-mid t-sub" :x="[190, 366, 570][i]" y="44">{{ t }}</text>
      </g>
      <text class="t-strong" x="12" y="82">JavaScript</text>
      <rect class="box" x="150" y="62" width="80" height="40" rx="6" />
      <text class="t-mid" x="190" y="82">書いた</text>
      <path class="line" d="M234 82 H 466 m -8 -6 l 8 6 l -8 6" />
      <text class="t-mid t-sub halo" x="350" y="82">何も言われない</text>
      <rect class="box" :class="c.ok ? 'good' : 'bad'" x="472" y="62" width="196" height="40" rx="6" />
      <text class="t-mid t-strong t-mono" :class="c.ok ? 't-good' : 't-bad'" x="570" y="82">{{ c.js }}</text>
      <text class="t-strong" x="12" y="150">TypeScript</text>
      <rect class="box" x="150" y="130" width="80" height="40" rx="6" />
      <text class="t-mid" x="190" y="150">書いた</text>
      <path class="line" d="M234 150 H 260 m -8 -6 l 8 6 l -8 6" />
      <template v-if="c.ok">
        <rect class="box good" x="266" y="130" width="170" height="40" rx="6" />
        <text class="t-mid t-good" x="351" y="150">{{ c.ts }}</text>
        <path class="line" d="M440 150 H 466 m -8 -6 l 8 6 l -8 6" />
        <rect class="box good" x="472" y="130" width="196" height="40" rx="6" />
        <text class="t-mid t-strong t-mono t-good" x="570" y="150">2500</text>
      </template>
      <template v-else>
        <rect class="box accent" x="266" y="130" width="270" height="40" rx="6" />
        <text class="t-mid t-accent" x="401" y="150">{{ c.ts }}</text>
        <text class="t-sub" x="550" y="150">ここで止まる</text>
        <text class="t-sub" style="font-size: 12px" x="150" y="194">その場で直して、もう一度調べる</text>
      </template>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
