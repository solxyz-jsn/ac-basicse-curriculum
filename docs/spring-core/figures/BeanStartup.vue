<script setup lang="ts">
// spring-core/01:コンテナが Bean を作る順番。名前は samples/spring-core/01/beans.out
import { ref } from 'vue'

const steps = [
  { b: '1 探す', n: 'パッケージの下を調べ、印の付いたクラスと @Bean のメソッドを見つける。まだ何も作っていない。' },
  { b: '2 相手のないものを作る', n: 'ほかのものを必要としないので、すぐに作れる。' },
  { b: '3 渡して作る', n: 'OrderService のコンストラクタに、作っておいた 2 つを渡す。' },
  { b: '4 使い回す', n: 'OrderImporter にも、同じ OrderService を渡す。新しくは作らない。だから、Bean は 1 つ。' }
]
const n = ref(0)
const beans = [
  { t: 'memoryStockRepository', x: 20, y: 14, at: 1 }, { t: 'clock', x: 20, y: 104, at: 1 },
  { t: 'orderService', x: 280, y: 59, at: 2 }, { t: 'orderImporter', x: 490, y: 59, at: 3 }
]
const w = (t: string) => t === 'memoryStockRepository' || t === 'clock' ? 200 : 150
</script>

<template>
  <div>
    <div class="fx-controls">
      <div class="fx-seg" role="radiogroup" aria-label="起動の段階">
        <button v-for="(x, i) in steps" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 160" role="img" aria-label="4 つの Bean が、どの順に作られ、どこへ渡されるか">
      <path class="line" :class="n >= 2 ? 'accent' : 'dash'" d="M224 36 L 272 72 m -10 -2 l 10 2 l -3 -10" />
      <path class="line" :class="n >= 2 ? 'accent' : 'dash'" d="M224 126 L 272 92 m -4 10 l 4 -10 l -10 2" />
      <path class="line" :class="n >= 3 ? 'accent' : 'dash'" d="M434 81 H 482 m -8 -6 l 8 6 l -8 6" />
      <g v-for="b in beans" :key="b.t">
        <rect class="box" :class="n >= b.at ? (n === b.at ? 'accent' : 'good') : ''" :opacity="n >= b.at ? 1 : 0.5" :x="b.x" :y="b.y" :width="w(b.t)" height="44" rx="6" />
        <text class="t-mono t-mid" :class="n === b.at ? 't-accent' : ''" :x="b.x + w(b.t) / 2" :y="b.y + 22">{{ b.t }}</text>
      </g>
    </svg>
    <p class="fx-note">{{ steps[n].n }}</p>
  </div>
</template>
