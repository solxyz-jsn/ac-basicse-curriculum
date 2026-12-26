<script setup lang="ts">
// ap-server/04 全体像:ログインの記録の場所。結果は samples/ap-server/04/balance.out
import { computed, ref } from 'vue'

const cases = [
  { b: '順番に振り分け', to: [2, 1, 2, 1], ok: [0, 1, 0, 1], n: 'ap2 に当たった回だけ、ログインの画面に戻る。2 回に 1 回なので、「たまに」と報告される。' },
  { b: '同じ AP に', to: [1, 1, 1, 1], ok: [1, 1, 1, 1], n: '佐藤さんは、ずっと ap1 が担当する。ap1 が動いている間は、困らない。' },
  { b: '同じ AP に + ap1 停止', to: [2, 2, 2, 2], ok: [0, 0, 0, 0], n: '記録は、ap1 のメモリーと一緒に消えた。ap1 の担当だった人は、全員ログインし直しになる。' },
  { b: '共通の場所 + ap1 停止', to: [2, 2, 2, 2], ok: [1, 1, 1, 1], n: 'ap2 も同じ記録を見られるので、続けられる。昼間でも、1 台ずつ入れ替えられる。' }
]
const n = ref(0)
const c = computed(() => cases[n.value])
const down = computed(() => n.value >= 2)
const shared = computed(() => n.value === 3)
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>構成</span>
      <div class="fx-seg" role="radiogroup" aria-label="構成">
        <button v-for="(x, i) in cases" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 210" role="img" aria-label="ロードバランサーと 2 台の AP、ログインの記録の場所">
      <rect class="box" x="20" y="44" width="90" height="50" rx="6" />
      <text class="t-strong t-mid" x="65" y="69">佐藤さん</text>
      <path class="line" d="M116 69 H 152 m -8 -6 l 8 6 l -8 6" />
      <rect class="box" x="158" y="44" width="80" height="50" rx="6" />
      <text class="t-strong t-mid" x="198" y="69">LB</text>
      <path class="line" :class="down ? 'dash' : c.to.includes(1) ? 'accent' : 'dash'" d="M244 60 L 306 40" />
      <path class="line" :class="c.to.includes(2) ? 'accent' : 'dash'" d="M244 78 L 306 104" />
      <rect class="box" :class="down ? 'bad' : ''" x="310" y="14" width="190" height="48" rx="6" />
      <text class="t-strong" :class="down ? 't-bad' : ''" x="324" y="38">{{ down ? 'ap1(停止)' : 'ap1' }}</text>
      <template v-if="!down">
        <rect class="box good" x="372" y="22" width="118" height="32" rx="4" />
        <text class="t-mid t-good" style="font-size: 12px" x="431" y="38">記録: 佐藤</text>
      </template>
      <rect class="box" x="310" y="80" width="190" height="48" rx="6" />
      <text class="t-strong" x="324" y="104">ap2</text>
      <text class="t-sub" style="font-size: 12px" x="372" y="104">{{ shared ? '共通の場所を見る' : '記録なし' }}</text>
      <template v-if="shared">
        <path class="line good" d="M504 104 H 536 m -8 -6 l 8 6 l -8 6" />
        <rect class="box good" x="542" y="80" width="118" height="48" rx="6" />
        <text class="t-mid t-good" style="font-size: 12px" x="601" y="104">記録: 佐藤</text>
      </template>
      <text class="t-sub" x="20" y="154">開いた画面</text>
      <g v-for="(t, i) in c.to" :key="i">
        <rect class="box" :class="c.ok[i] ? 'good' : 'bad'" :x="20 + i * 162" y="168" width="152" height="34" rx="6" />
        <text class="t-mid" :class="c.ok[i] ? 't-good' : 't-bad'" style="font-size: 13px" :x="96 + i * 162" y="185">ap{{ t }}: {{ c.ok[i] ? '自分の画面' : 'ログインの画面' }}</text>
      </g>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
