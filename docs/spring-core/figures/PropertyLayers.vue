<script setup lang="ts">
// spring-core/03 全体像:orders.fee がどこから来るか。800 / 700 / 900 と prod の timeout は samples/spring-core/03/profiles.out と同じ
import { computed, ref } from 'vue'

const layers = [
  { k: 'arg', t: '起動の引数', w: '--orders.fee=900', fee: '900' },
  { k: 'env', t: '環境変数', w: 'ORDERS_FEE=700', fee: '700' },
  { k: 'prod', t: 'application-prod.yml', w: '(送料は書いていない)', fee: '' },
  { k: 'yml', t: 'application.yml', w: 'orders.fee: 800', fee: '800' }
]
const cases = [
  { b: 'ファイルだけ', on: ['yml'], n: '既定の値。開発の PC では、これだけで動く。' },
  { b: '+ 本番用', on: ['yml', 'prod'], n: '本番用のファイルには、変えるものだけが書いてある。書いていない送料は、下の層の値が透けて見える。' },
  { b: '+ 環境変数', on: ['yml', 'prod', 'env'], n: 'ファイルを書き換えなくても、サーバーの側で変えられる。知らないと「yml を直したのに効かない」になる。' },
  { b: '+ 引数', on: ['yml', 'prod', 'env', 'arg'], n: 'いちばん強い。一時的に試すときに使い、ふだんの起動には残さない。' }
]
const n = ref(0)
const c = computed(() => cases[n.value])
const win = computed(() => layers.find(l => c.value.on.includes(l.k) && l.fee)!)
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>値を置いた場所</span>
      <div class="fx-seg" role="radiogroup" aria-label="値を置いた場所">
        <button v-for="(x, i) in cases" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 214" role="img" aria-label="設定の 4 つの層と、使われる送料の値">
      <text class="t-sub" x="20" y="12">強い</text>
      <g v-for="(l, i) in layers" :key="l.k">
        <rect class="box" :class="win.k === l.k ? 'accent' : ''" :opacity="c.on.includes(l.k) ? 1 : 0.3" x="20" :y="24 + i * 42" width="460" height="36" rx="5" />
        <text :opacity="c.on.includes(l.k) ? 1 : 0.4" x="34" :y="42 + i * 42">{{ l.t }}</text>
        <text v-if="c.on.includes(l.k)" class="t-mono" :class="win.k === l.k ? 't-accent' : ''" x="216" :y="42 + i * 42">{{ l.w }}</text>
      </g>
      <text class="t-sub" x="20" y="202">弱い</text>
      <path class="line accent" d="M484 108 H 520 m -8 -6 l 8 6 l -8 6" />
      <rect class="box good" x="528" y="76" width="132" height="64" rx="8" />
      <text class="t-sub t-mid" x="594" y="94">使われる送料</text>
      <text class="t-strong t-good t-mid" x="594" y="120">{{ win.fee }} 円</text>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
