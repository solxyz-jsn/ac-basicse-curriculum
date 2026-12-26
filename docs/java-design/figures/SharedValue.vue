<script setup lang="ts">
// java-design/03 全体像:値段のオブジェクトの共有。値は samples/java-design/03/expected.txt
import { computed, ref } from 'vue'

const n = ref(1)
const opts = ['値引きの前', '中身を書き換える', '新しく作って返す']
const bad = computed(() => n.value === 1)
const split = computed(() => n.value === 2)
const notes = [
  'ノートとペンの変数には、同じ場所が入っている。オブジェクトは、1 つしかない。',
  '「ノートを値引き」したつもりが、共有しているものを書き換えた。ペンの画面を調べても、原因は見つからない。',
  '900 円の新しいものを作り、ノートだけが、そちらを指す。ペンの 1,000 円は、だれにも変えられない。'
]
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>値引きの仕方</span>
      <div class="fx-seg" role="radiogroup" aria-label="値引きの仕方">
        <button v-for="(x, i) in opts" :key="x" role="radio" :aria-checked="n === i" @click="n = i">{{ x }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 178" role="img" aria-label="ノートとペンの変数が指す、値段のオブジェクト">
      <text class="t-sub" x="60" y="12">変数</text>
      <text class="t-sub" x="350" y="12">オブジェクト</text>
      <rect class="box" x="60" y="26" width="120" height="40" rx="6" />
      <text class="t-strong t-mid" x="120" y="46">ノート</text>
      <rect class="box" x="60" y="90" width="120" height="40" rx="6" />
      <text class="t-strong t-mid" x="120" y="110">ペン</text>
      <path class="line" :class="split ? 'good' : ''" :d="split ? 'M186 46 H 342 m -8 -6 l 8 6 l -8 6' : 'M186 46 L 342 100 m -9.5 2.5 l 9.5 -2.5 l -5.5 -8.5'" />
      <path class="line" d="M186 110 H 342 m -8 -6 l 8 6 l -8 6" />
      <template v-if="split">
        <rect class="box good" x="350" y="26" width="130" height="40" rx="6" />
        <text class="t-strong t-mid t-good" x="415" y="46">900 円</text>
        <text class="t-good" x="494" y="46">新しく作った</text>
      </template>
      <rect class="box" :class="bad ? 'bad' : ''" x="350" y="90" width="130" height="40" rx="6" />
      <text class="t-strong t-mid" :class="bad ? 't-bad' : ''" x="415" y="110">{{ bad ? '900 円' : '1,000 円' }}</text>
      <text v-if="bad" class="t-bad" x="494" y="110">書き換えた</text>
      <text class="t-strong" :class="bad ? 't-bad' : split ? 't-good' : ''" x="60" y="160">ノート {{ n ? '900' : '1,000' }} 円、ペン {{ bad ? '900' : '1,000' }} 円</text>
    </svg>
    <p class="fx-note">{{ notes[n] }}</p>
  </div>
</template>
