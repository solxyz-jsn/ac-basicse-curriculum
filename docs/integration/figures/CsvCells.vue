<script setup lang="ts">
// integration/01 全体像:1 件の CSV を 2 通りに読む。結果は samples/integration/01/expected.txt(split は 2 行目が 4 個)
import { computed, ref } from 'vue'

const opts = ['改行とカンマで切る', '囲みを見て読む']
const n = ref(0)
const cells = computed(() =>
  n.value === 0
    ? [
        { t: '0012', y: 0, x: 0, w: 90, c: '' }, { t: '"青葉商事', y: 0, x: 100, w: 150, c: 'bad' },
        { t: ' 東京"', y: 0, x: 260, w: 150, c: 'bad' }, { t: '"1 行目', y: 0, x: 420, w: 150, c: 'bad' },
        { t: '2 行目"', y: 1, x: 0, w: 150, c: 'bad' }
      ]
    : [
        { t: '0012', y: 0, x: 0, w: 90, c: 'good' }, { t: '青葉商事, 東京', y: 0, x: 100, w: 200, c: 'good' },
        { t: '1 行目⏎2 行目', y: 0, x: 310, w: 200, c: 'good' }
      ]
)
const notes = [
  '1 件が 2 件になり、名前が 2 つに割れ、「"」もデータに残った。3 番目の列が備考のはずなのに、住所が入っている。',
  '「"」で囲まれた中のカンマと改行は、ただの文字として読む。項目は、はじめから 3 つだった。'
]
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>読み方</span>
      <div class="fx-seg" role="radiogroup" aria-label="CSV の読み方">
        <button v-for="(x, i) in opts" :key="x" role="radio" :aria-checked="n === i" @click="n = i">{{ x }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 204" role="img" aria-label="届いた CSV と、読んだ結果の項目">
      <text class="t-sub" x="20" y="12">届いた 1 件</text>
      <rect class="box" x="20" y="24" width="640" height="56" rx="6" />
      <text class="t-mono" style="font-size: 14px" x="36" y="42">0012,"青葉商事, 東京","1 行目⏎</text>
      <text class="t-mono" style="font-size: 14px" x="36" y="64">2 行目"⏎</text>
      <text class="t-sub" x="20" y="104">読んだ結果</text>
      <text class="t-end" :class="n ? 't-good' : 't-bad'" x="660" y="104">{{ n ? '1 件、項目は 3 つ' : '2 件、項目は 4 つと 1 つ' }}</text>
      <g v-for="c in cells" :key="n + c.t">
        <rect class="box" :class="c.c" :x="20 + c.x" :y="118 + c.y * 42" :width="c.w" height="34" rx="4" />
        <text class="t-mono t-mid" :class="c.c ? 't-' + c.c : ''" style="font-size: 14px" :x="20 + c.x + c.w / 2" :y="135 + c.y * 42">{{ c.t }}</text>
      </g>
    </svg>
    <p class="fx-note">{{ notes[n] }}</p>
  </div>
</template>
