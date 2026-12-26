<script setup lang="ts">
// pm/02 全体像:samples/pm/02/Main.java の 5 つの作業と、10 万回のくじ引きの結果(expected.txt)
import { computed, ref } from 'vue'

const works = [
  { n: '画面', b: 20, l: 25, w: 50 }, { n: 'DB', b: 8, l: 10, w: 20 }, { n: '帳票', b: 10, l: 15, w: 40 },
  { n: '連携', b: 10, l: 20, w: 60 }, { n: 'テスト', b: 25, l: 30, w: 55 }
]
const picks = [
  { b: '100(足しただけ)', v: 100, p: 1, n: '作業ごとの「いちばんありそうな値」を足した。うまくいかないときの伸びが、どこにも入っていない。10 万回のうち、収まったのは約 1%。' },
  { b: '132', v: 132, p: 50, n: '2 回に 1 回は超える。社内の目標にはなるが、顧客への約束には向かない。' },
  { b: '146', v: 146, p: 80, n: '5 回に 4 回は収まる。100 との差の 46 は、水増しではなく、幅から計算した余裕。' }
]
const n = ref(0)
const c = computed(() => picks[n.value])
const x = (v: number) => 110 + v * 5
const t = (v: number) => 110 + (v - 73) * 3.5
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>見積もりの値(人日)</span>
      <div class="fx-seg" role="radiogroup" aria-label="見積もりの値">
        <button v-for="(k, i) in picks" :key="k.b" role="radio" :aria-checked="n === i" @click="n = i">{{ k.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 262" role="img" aria-label="5 つの作業の幅と、合計の幅">
      <g v-for="(w, i) in works" :key="w.n">
        <text x="16" :y="24 + i * 28">{{ w.n }}</text>
        <rect class="box" :x="x(w.b)" :y="16 + i * 28" :width="(w.w - w.b) * 5" height="16" rx="3" />
        <circle class="box accent" :cx="x(w.l)" :cy="24 + i * 28" r="6" />
        <text class="t-sub" :x="x(w.w) + 8" :y="24 + i * 28">{{ w.b }} 〜 {{ w.w }}(ありそうな値 {{ w.l }})</text>
      </g>
      <line class="line dash" x1="16" x2="664" y1="160" y2="160" />
      <text class="t-strong" x="16" y="196">合計</text>
      <rect class="box" :x="t(73)" y="186" :width="(225 - 73) * 3.5" height="20" rx="3" />
      <rect class="box" :class="c.p >= 80 ? 'good' : c.p >= 50 ? 'accent' : 'bad'" :x="t(73)" y="186" :width="(c.v - 73) * 3.5" height="20" rx="3" />
      <text class="t-sub t-mid" :x="t(73)" y="176">73</text>
      <text class="t-sub t-mid" :x="t(225)" y="176">225</text>
      <text class="t-mid" :x="t(c.v)" y="176">{{ c.v }}</text>
      <text class="t-strong" :class="c.p >= 80 ? 't-good' : c.p >= 50 ? 't-accent' : 't-bad'" x="16" y="240">収まる見込み {{ c.p }}%</text>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
