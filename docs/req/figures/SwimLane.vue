<script setup lang="ts">
// req/02 全体像:samples/req/02 の as-is.csv、to-be.csv、expected.txt
import { computed, ref } from 'vue'

const lanes = ['営業', '課長', '倉庫', '経理', 'システム']
const flows = [
  {
    b: '今(As-Is)',
    // [列, 担当, 言葉, 行き先のない分かれ道]
    s: [[0, 0, '紙に書く', 0], [1, 1, '決める', 1], [2, 0, 'FAX', 0], [3, 2, '照らす', 0], [4, 2, '戻すか決める', 1], [5, 2, '在庫に入力', 0], [6, 3, '赤伝を入力', 0]],
    t: '作業 49 分 / 人から人へ渡す 4 回 / 行き先のない分かれ道 2 つ',
    c: 't-bad',
    n: '赤い 2 か所は、「いいえ」「捨てる」のときにどうするかを、だれも説明できなかった。システムにすると、ここで必ず止まる。'
  },
  {
    b: '新しい流れ(To-Be)',
    s: [[0, 0, '登録する', 0], [1, 4, '規程と照合', 0], [2, 1, '特例を決める', 0], [3, 2, '状態を選ぶ', 0], [4, 4, '在庫と会計へ', 0], [5, 3, '確定する', 0]],
    t: '作業 22 分 / 人から人へ渡す 2 回 / 行き先のない分かれ道 0',
    c: 't-good',
    n: '入力は 1 回だけ。課長が見るのは特例だけになる。減った時間より、判断する人と場所が決まったことのほうが大きい。'
  }
]
const n = ref(0)
const f = computed(() => flows[n.value])
const x = (i: number) => 78 + i * 86
const y = (l: number) => 24 + l * 36
// 箱と箱のすき間を、縦の線でつなぐ
const path = computed(() => f.value.s.slice(1).map(([c, l], i) => {
  const from = f.value.s[i]
  return `M ${x(from[0] as number) + 78} ${y(from[1] as number)} h 5 V ${y(l as number)} H ${x(c as number)}`
}).join(' '))
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>返品の流れ</span>
      <div class="fx-seg" role="radiogroup" aria-label="今の流れと新しい流れ">
        <button v-for="(k, i) in flows" :key="k.b" role="radio" :aria-checked="n === i" @click="n = i">{{ k.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 220" role="img" aria-label="担当ごとの列に並べた、返品の作業の流れ">
      <g v-for="(l, i) in lanes" :key="l">
        <line class="line dash" x1="10" x2="670" :y1="y(i) + 18" :y2="y(i) + 18" />
        <text class="t-sub" x="10" :y="y(i)">{{ l }}</text>
      </g>
      <path class="line" :d="path" />
      <g v-for="[c, l, w, open] in f.s" :key="c">
        <rect class="box" :class="open ? 'bad' : l === 4 ? 'accent' : ''" :x="x(c as number)" :y="y(l as number) - 14" width="78" height="28" rx="5" />
        <text class="t-mid" :x="x(c as number) + 39" :y="y(l as number)" style="font-size: 12px">{{ w }}</text>
      </g>
      <text class="t-strong" :class="f.c" x="10" y="208">{{ f.t }}</text>
    </svg>
    <p class="fx-note">{{ f.n }}</p>
  </div>
</template>
