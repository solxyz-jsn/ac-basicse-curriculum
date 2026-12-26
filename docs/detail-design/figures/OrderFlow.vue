<script setup lang="ts">
// detail-design/01 全体像:受注登録の流れと、場合ごとの道筋。番号は samples/detail-design/01/design.txt
import { computed, ref } from 'vue'

const cases = [
  { b: '登録できる', stop: 5, msg: '受注番号を返す', undo: '', n: '正常な道は 1 本だけ。設計書を読むとき、ここで満足しないこと。' },
  { b: '入力の誤り', stop: 1, msg: 'E001 / E002', undo: '', n: 'まだ何も変えていないので、後始末は要らない。' },
  { b: '得意先がない', stop: 2, msg: 'E003', undo: '', n: 'DB を見ないと分からない誤り。ここでも、まだ何も変えていない。' },
  { b: '在庫が足りない', stop: 3, msg: 'E004', undo: '引き当てた分を戻す', n: 'すでに在庫を減らした後なので、後始末が要る。「戻す」と書かれていなければ、必ず質問する。' }
]
const n = ref(0)
const c = computed(() => cases[n.value])
const steps = [
  { t: '1. 入力は正しいか', d: true }, { t: '2. 得意先はあるか', d: true }, { t: '3. 在庫は足りるか', d: true }, { t: '4. 受注を保存する', d: false }
]
const Y = (i: number) => 44 + i * 50
const on = (i: number) => i < c.value.stop
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>場合</span>
      <div class="fx-seg" role="radiogroup" aria-label="受注登録の場合">
        <button v-for="(x, i) in cases" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 284" role="img" aria-label="受注登録の流れ図で、選んだ場合に通る道と、終わり方">
      <rect class="box accent" x="110" y="6" width="120" height="26" rx="13" />
      <text class="t-mid" x="170" y="19">始まり</text>
      <g v-for="(s, i) in steps" :key="s.t">
        <path class="line" :class="on(i) ? 'accent' : 'dash'" :d="`M170 ${Y(i) - 11} V ${Y(i) - 1}`" />
        <path v-if="s.d" class="box" :class="on(i) ? (c.stop === i + 1 ? 'bad' : 'accent') : ''" :d="`M170 ${Y(i)} L 300 ${Y(i) + 19} L 170 ${Y(i) + 38} L 40 ${Y(i) + 19} Z`" />
        <rect v-else class="box" :class="on(i) ? 'accent' : ''" x="80" :y="Y(i) + 2" width="180" height="34" rx="3" />
        <text class="t-mid" x="170" :y="Y(i) + 19">{{ s.t }}</text>
        <template v-if="s.d">
          <path class="line" :class="c.stop === i + 1 ? 'bad' : 'dash'" :d="`M304 ${Y(i) + 19} H 350 m -7 -5 l 7 5 l -7 5`" />
          <text class="t-sub" x="308" :y="Y(i) + 8">いいえ</text>
          <template v-if="i === 2">
            <rect class="box" :class="c.stop === 3 ? 'bad' : ''" x="356" :y="Y(i) + 2" width="150" height="34" rx="3" />
            <text class="t-mid t-sub" x="431" :y="Y(i) + 19">引き当てた分を戻す</text>
            <path class="line" :class="c.stop === 3 ? 'bad' : 'dash'" :d="`M510 ${Y(i) + 19} H 530 m -7 -5 l 7 5 l -7 5`" />
          </template>
          <rect class="box" :class="c.stop === i + 1 ? 'bad' : ''" :x="i === 2 ? 536 : 356" :y="Y(i) + 5" width="124" height="28" rx="14" />
          <text class="t-mid" :class="c.stop === i + 1 ? 't-strong t-bad' : ''" :x="i === 2 ? 598 : 418" :y="Y(i) + 19">{{ ['E001 / E002', 'E003', 'E004'][i] }}</text>
        </template>
      </g>
      <path class="line" :class="c.stop === 5 ? 'accent' : 'dash'" d="M170 232 V 244" />
      <rect class="box" :class="c.stop === 5 ? 'good' : ''" x="80" y="248" width="180" height="28" rx="14" />
      <text class="t-mid" :class="c.stop === 5 ? 't-strong t-good' : ''" x="170" y="262">5. 受注番号を返す</text>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
