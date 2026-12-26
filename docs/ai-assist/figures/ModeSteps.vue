<script setup lang="ts">
// ai-assist/01 全体像:3 つの形で、AI がすることと人がすること(一般的な使い方の整理)
import { computed, ref } from 'vue'

const steps = ['仕様を決める', 'コードを書く', 'ファイルに反映', '動かす', '直す', '正しいか判断']
const modes = [
  { b: '補完', ai: [1], n: '書くのは半分ずつ。1 行ごとに、採用するかを自分で決める。速いので、読まずに Tab キーを押しやすい。' },
  { b: '会話', ai: [1, 4], n: '案を出すのは AI、貼り付けて動かすのは人。AI は、見せたもの以外を知らない。' },
  { b: 'エージェント', ai: [1, 2, 3, 4], n: '書いて、動かして、直すまでを AI が繰り返す。だからこそ、最初に決めることと、最後に確かめることの重みが増す。' }
]
const n = ref(0)
const m = computed(() => modes[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>形</span>
      <div class="fx-seg" role="radiogroup" aria-label="AI 支援の形">
        <button v-for="(x, i) in modes" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 170" role="img" aria-label="作業の 6 つの段階を、AI と人のどちらが受け持つか">
      <text class="t-strong" x="20" y="62">AI</text>
      <text class="t-strong" x="20" y="130">人</text>
      <line class="line dash" x1="20" x2="660" y1="96" y2="96" />
      <g v-for="(s, i) in steps" :key="s">
        <text class="t-sub t-mid" :x="104 + i * 101" y="16">{{ i + 1 }}</text>
        <rect class="box" :class="m.ai.includes(i) ? 'accent' : i === 0 || i === 5 ? 'good' : ''" :x="56 + i * 101" :y="m.ai.includes(i) ? 40 : 108" width="96" height="44" rx="5" />
        <text class="t-sub t-mid" :x="104 + i * 101" :y="m.ai.includes(i) ? 62 : 130">{{ s }}</text>
      </g>
    </svg>
    <p class="fx-note">{{ m.n }}</p>
  </div>
</template>
