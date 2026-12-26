<script setup lang="ts">
// review/03:同じ状態を 2 通りに数える。値は samples/review/03 の tasks.csv と expected.txt
import { computed, ref } from 'vue'

const tasks = [
  { t: '受注登録', e: 16, s: 16, r: 0 }, { t: '受注検索', e: 12, s: 14, r: 0 }, { t: '受注取消', e: 12, s: 10, r: 12 }, { t: '帳票', e: 8, s: 0, r: 10 }
]
const by = ref(0)
const modes = [
  { b: '使った時間で数える', big: '83 %', n: '見積 48 時間のうち、40 時間を使った。使った時間は、進んだ量ではない。迷っていた時間も「進捗」に入ってしまう。' },
  { b: '終わった作業で数える', big: '58 %', n: '完了した 2 つの見積は 28 時間。途中のものは 0 と数える。少し厳しいが、後から減ることがない。' },
  { b: '残りを見る', big: 'あと 22 時間', n: '取消は、10 時間使って、まだ 12 時間残っている。期限までに使えるのが 8 時間なら、14 時間足りないと言える。' }
]
const m = computed(() => modes[by.value])
const W = 13
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>数え方</span>
      <div class="fx-seg" role="radiogroup" aria-label="進み具合の数え方">
        <button v-for="(x, i) in modes" :key="x.b" role="radio" :aria-checked="by === i" @click="by = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 206" role="img" aria-label="4 つの作業の見積時間、使った時間、残り時間と、選んだ数え方での進み具合">
      <g v-for="(t, i) in tasks" :key="t.t">
        <text x="20" :y="25 + i * 38">{{ t.t }}</text>
        <rect class="box" :class="by === 0 ? 'accent' : by === 1 ? (t.r === 0 ? 'good' : '') : ''" x="110" :y="10 + i * 38" :width="Math.max((by === 1 ? (t.r === 0 ? t.e : 0) : t.s) * W, 0)" height="30" rx="3" />
        <rect v-if="by === 2 && t.r" class="box bad" :x="110 + t.s * W" :y="10 + i * 38" :width="t.r * W" height="30" rx="3" />
        <line class="line dash" :x1="110 + t.e * W" :x2="110 + t.e * W" :y1="8 + i * 38" :y2="42 + i * 38" />
        <text class="t-sub" x="440" :y="25 + i * 38">見積 {{ t.e }}</text>
        <text class="t-sub" x="510" :y="25 + i * 38">使った {{ t.s }}</text>
        <text class="t-sub" :class="by === 2 && t.r ? 't-bad' : ''" x="594" :y="25 + i * 38">残り {{ t.r }}</text>
      </g>
      <text class="t-strong" x="20" y="188">{{ m.big }}</text>
      <text class="t-sub" x="160" y="188">点線は、最初の見積</text>
    </svg>
    <p class="fx-note">{{ m.n }}</p>
  </div>
</template>
