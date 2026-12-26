<script setup lang="ts">
// ai-docs/02 全体像:下書きの 1 行と、コードの動き。結果は samples/ai-docs/02/expected.txt
import { computed, ref } from 'vue'

const cases = [
  { b: 'D2', doc: '区分が G のとき、2 倍になる', ex: '1,000 円、区分 G', want: '20', got: '20', cls: 'good', say: '合っている', n: '合った例を 1 つ見て、残りも正しいと思ってしまうのが、いちばん危ない。' },
  { b: 'D3', doc: '1 回の上限は 5,000 ポイント', ex: '600,000 円、区分 G', want: '5,000', got: '10,000', cls: 'bad', say: '違う', n: '上限を掛けた後で、2 倍にしていた。区分 N だけで試すと、5,000 で合ってしまう。' },
  { b: 'D4', doc: '返品では、ポイントを付けない', ex: '-1,000 円、区分 N', want: '0', got: '-10', cls: 'bad', say: '違う', n: 'コードに、返品の処理はどこにもない。「あるはずだ」という常識が書かせた 1 行。' },
  { b: 'D5', doc: '毎月 20 日は、500 ポイントを足す', ex: '500 円、20 日', want: '505', got: '5', cls: 'bad', say: '違う', n: '1,000 円以上、という条件が抜けていた。' },
  { b: 'D6', doc: '上限は、不正な利用を防ぐため', ex: '(例を作れない)', want: '—', got: '—', cls: 'accent', say: '分からない', n: '理由は、コードに書いていない。動かしても確かめられないので、人に聞く。' }
]
const n = ref(1)
const c = computed(() => cases[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>下書きの行</span>
      <div class="fx-seg" role="radiogroup" aria-label="下書きの行">
        <button v-for="(x, i) in cases" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 190" role="img" :aria-label="`${c.b} ${c.doc}。${c.say}`">
      <rect class="box" x="12" y="8" width="656" height="38" rx="6" />
      <text class="t-strong" x="28" y="27">{{ c.b }}</text>
      <text x="70" y="27">{{ c.doc }}</text>
      <path class="line" d="M340 50 V 72 m -6 -8 l 6 8 l 6 -8" />
      <text class="t-sub" x="360" y="62">例: {{ c.ex }}</text>
      <rect class="box" x="12" y="80" width="316" height="62" rx="6" />
      <text class="t-sub" x="28" y="98">下書きのとおりなら</text>
      <text class="t-mono t-strong" x="28" y="122">{{ c.want }}</text>
      <rect class="box" :class="c.cls" x="352" y="80" width="316" height="62" rx="6" />
      <text class="t-sub" x="368" y="98">コードを動かすと</text>
      <text class="t-mono t-strong" :class="'t-' + c.cls" x="368" y="122">{{ c.got }}</text>
      <text class="t-end t-strong" :class="'t-' + c.cls" x="668" y="170">{{ c.say }}</text>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
