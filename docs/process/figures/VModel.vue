<script setup lang="ts">
// process/03 全体像:間違いが入った工程と、それを確かめるテストの対応
import { computed, ref } from 'vue'

const left = ['要件定義', '基本設計', '詳細設計', '製造']
const right = ['受入テスト', '結合 / 総合テスト', '単体テスト']
const notes = [
  { eg: '「離島」に沖縄を含むかを、決めていなかった', back: '要件から、設計、コード、すべてのテストまで', n: '全員が、間違った要件に正しく従う。顧客が使ってみるまで、だれも気づけない。' },
  { eg: '送料の欄を、商品を変えたときに計算し直すと書き忘れた', back: '基本設計から、結合テストまで', n: '部品は設計どおりなので、単体テストは通る。つないで画面で動かしたときに見つかる。' },
  { eg: '「以上」を「より大きい」と書き写した', back: '詳細設計から、単体テストまで', n: '期待値を基本設計と照らして決めていれば、単体テストで見つかる。詳細設計だけを見ていると、次の結合テストまで残る。' },
  { eg: '>= と書くところを > と書いた', back: 'コードと、単体テスト', n: 'いちばん浅い戻り。10,000 円ちょうどのテストが 1 つあれば、その日のうちに見つかる。' }
]
const n = ref(0)
const test = computed(() => Math.min(n.value, 2))
const LX = (i: number) => 20 + i * 55
const RX = (i: number) => 480 - i * 55
const Y = (i: number) => 12 + i * 44
const inRange = (i: number) => i >= n.value
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>間違いが入った工程</span>
      <div class="fx-seg" role="radiogroup" aria-label="間違いが入った工程">
        <button v-for="(x, i) in left" :key="x" role="radio" :aria-checked="n === i" @click="n = i">{{ x }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 232" role="img" aria-label="V 字に並べた工程で、間違いが入った場所と、見つかるテスト、その間のやり直しの範囲">
      <g v-for="(t, i) in left" :key="t">
        <rect class="box" :class="i === n ? 'bad' : inRange(i) ? 'accent' : ''" :x="i === 3 ? 250 : LX(i)" :y="Y(i)" width="180" height="34" rx="6" />
        <text class="t-mid" :class="i === n ? 't-strong t-bad' : ''" :x="(i === 3 ? 250 : LX(i)) + 90" :y="Y(i) + 17">{{ t }}</text>
      </g>
      <g v-for="(t, i) in right" :key="t">
        <path class="line" :class="i === test ? 'good' : 'dash'" :d="`M${LX(i) + 184} ${Y(i) + 17} H ${RX(i) - 4}`" />
        <rect class="box" :class="i === test ? 'good' : inRange(i) ? 'accent' : ''" :x="RX(i)" :y="Y(i)" width="180" height="34" rx="6" />
        <text class="t-mid" :class="i === test ? 't-strong t-good' : ''" :x="RX(i) + 90" :y="Y(i) + 17">{{ t }}</text>
      </g>
      <text class="t-sub" x="20" y="202">例: {{ notes[n].eg }}</text>
      <text class="t-strong" x="20" y="222">やり直す範囲: {{ notes[n].back }}</text>
    </svg>
    <p class="fx-note">{{ notes[n].n }}</p>
  </div>
</template>
