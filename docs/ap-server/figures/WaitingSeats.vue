<script setup lang="ts">
// ap-server/02 全体像:maxThreads=2 に、2 秒の処理を 4 つ。時間は samples/ap-server/02/threads.out(2 秒が 2 つ、4 秒が 2 つ)
import { computed, ref } from 'vue'

const opts = ['1 秒目', '3 秒目', '5 秒目']
const n = ref(0)
const notes = [
  '2 人とも、DB の返事を待っているだけ。CPU は暇なのに、3 番目と 4 番目の人は、始めてももらえない。',
  '先の 2 つが終わり、席が空いたので、次の 2 つが始まった。ここまで、画面は真っ白のまま。',
  '同じ 2 秒の処理なのに、後の 2 人は 4 秒かかった。遅いのは処理ではなく、待ち行列。'
]
const state = (i: number) => (n.value === 2 ? 2 : i < 2 ? (n.value === 0 ? 1 : 2) : n.value === 0 ? 0 : 1)
const seats = computed(() => (n.value === 0 ? ['1', '2'] : n.value === 1 ? ['3', '4'] : ['', '']))
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>時刻</span>
      <div class="fx-seg" role="radiogroup" aria-label="時刻">
        <button v-for="(x, i) in opts" :key="x" role="radio" :aria-checked="n === i" @click="n = i">{{ x }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 190" role="img" aria-label="4 つのリクエストと、2 つのスレッドの席">
      <text class="t-sub" x="20" y="12">リクエスト(どれも、DB を 2 秒待つ)</text>
      <g v-for="i in 4" :key="i">
        <rect class="box" :class="['bad', 'accent', 'good'][state(i - 1)]" x="20" :y="26 + (i - 1) * 40" width="270" height="32" rx="4" />
        <text class="t-strong" x="34" :y="42 + (i - 1) * 40">{{ i }}</text>
        <text class="t-end" :class="['t-bad', 't-accent', 't-good'][state(i - 1)]" x="276" :y="42 + (i - 1) * 40">{{ state(i - 1) === 2 ? `終わった(約 ${i < 3 ? 2 : 4} 秒)` : state(i - 1) === 1 ? '処理中' : '並んで待っている' }}</text>
      </g>
      <rect class="box" x="360" y="26" width="300" height="152" rx="8" />
      <text class="t-strong" x="378" y="46">Tomcat(働く人は 2 人)</text>
      <g v-for="(s, i) in seats" :key="i">
        <rect class="box" :class="s ? 'accent' : 'dash'" x="378" :y="62 + i * 54" width="264" height="44" rx="6" />
        <text x="394" :y="84 + i * 54">スレッド {{ i + 1 }}</text>
        <text class="t-end" :class="s ? 't-accent' : 't-sub'" x="628" :y="84 + i * 54">{{ s ? `${s} 番の、DB を待つ` : '空いている' }}</text>
      </g>
    </svg>
    <p class="fx-note">{{ notes[n] }}</p>
  </div>
</template>
