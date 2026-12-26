<script setup lang="ts">
// batch/01 全体像:8 件を 3 件ずつ。値は samples/batch/01/import.out
import { computed, ref } from 'vue'

const rows = ['A001', 'A002', 'A003', 'A004', 'A005', 'A006', 'A007', 'A008']
const steps = ['1 回目', '2 回目', '3 回目', '2 回目で失敗']
const n = ref(0)
const fail = computed(() => n.value === 3)
const from = computed(() => (fail.value ? 3 : n.value * 3))
const now = computed(() => rows.slice(from.value, from.value + 3))
const done = computed(() => (fail.value ? 3 : Math.min(8, from.value + 3)))
const notes = [
  '3 件を読んで確かめてから、1 回で書き、確定する。ここで落ちても、3 件は残る。',
  '次の 3 件。確定した分と、どこまで読んだかの記録が、一緒に進む。',
  '最後は 2 件。もう読むものがないので、あるだけで書いて終わる。',
  'A005 の金額が 0 だった。同じまとまりの A004 も書かれない。前に確定した 3 件は、そのまま残る。'
]
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>まとまり</span>
      <div class="fx-seg" role="radiogroup" aria-label="何回目のまとまりか">
        <button v-for="(x, i) in steps" :key="x" role="radio" :aria-checked="n === i" @click="n = i">{{ x }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 216" role="img" aria-label="ファイルの 8 件を 3 件ずつ、読む、確かめる、書くの順に処理する様子">
      <text class="t-sub" x="20" y="12">ファイル</text>
      <g v-for="(r, i) in rows" :key="r">
        <rect class="box" :class="now.includes(r) ? 'accent' : ''" x="20" :y="24 + i * 23" width="80" height="20" rx="3" :opacity="i < from ? 0.45 : 1" />
        <text class="t-mono t-mid" style="font-size: 12px" :class="now.includes(r) ? 't-accent' : ''" x="60" :y="34 + i * 23">{{ r }}</text>
      </g>
      <path class="line accent" d="M106 80 H 136 m -7 -5 l 7 5 l -7 5" />
      <rect class="box" x="144" y="50" width="110" height="60" rx="6" />
      <text class="t-strong t-mid" x="199" y="70">読む</text>
      <text class="t-sub t-mid" x="199" y="92">1 件ずつ</text>
      <path class="line accent" d="M260 80 H 284 m -7 -5 l 7 5 l -7 5" />
      <rect class="box" :class="fail ? 'bad' : ''" x="292" y="50" width="120" height="60" rx="6" />
      <text class="t-strong t-mid" :class="fail ? 't-bad' : ''" x="352" y="70">確かめる</text>
      <text class="t-mid" :class="fail ? 't-bad' : 't-sub'" x="352" y="92">{{ fail ? 'A005 金額が 0' : '1 件ずつ' }}</text>
      <path class="line" :class="fail ? 'dash' : 'accent'" d="M418 80 H 442 m -7 -5 l 7 5 l -7 5" />
      <rect class="box" :class="fail ? 'dash' : ''" x="450" y="50" width="100" height="60" rx="6" :opacity="fail ? 0.45 : 1" />
      <text class="t-strong t-mid" :opacity="fail ? 0.45 : 1" x="500" y="70">書く</text>
      <text class="t-sub t-mid" :opacity="fail ? 0.45 : 1" x="500" y="92">{{ fail ? 'しない' : now.length + ' 件まとめて' }}</text>
      <path class="line" :class="fail ? 'dash' : 'good'" d="M556 80 H 574 m -7 -5 l 7 5 l -7 5" />
      <text class="t-sub" x="582" y="12">DB</text>
      <g v-for="(r, i) in rows" :key="'d' + r">
        <rect class="box" :class="i < done ? 'good' : ''" x="582" :y="24 + i * 23" width="80" height="20" rx="3" :opacity="i < done ? 1 : 0.3" />
        <text v-if="i < done" class="t-mono t-mid t-good" style="font-size: 12px" x="622" :y="34 + i * 23">{{ r }}</text>
      </g>
      <rect class="box" :class="fail ? 'bad' : 'good'" x="144" y="144" width="406" height="40" rx="6" />
      <text class="t-strong" :class="fail ? 't-bad' : 't-good'" x="160" y="164">{{ fail ? '取り消し。DB は 3 件のまま' : `確定。DB は ${done} 件` }}</text>
    </svg>
    <p class="fx-note">{{ notes[n] }}</p>
  </div>
</template>
