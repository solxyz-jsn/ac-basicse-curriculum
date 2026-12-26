<script setup lang="ts">
// review/04 全体像:1 件の課題(samples/review/04 の K-01)で、ボールを持つ人が変わる様子
import { computed, ref } from 'vue'

const people = ['自分', 'リーダー', '顧客']
const steps = [
  { d: '11/25', at: 0, w: '「離島」の範囲が決まっていないことに気づき、登録する', bad: false, n: '課題は、気づいた人が書く。解決策がなくてもよい。' },
  { d: '11/26', at: 1, w: '聞き方と、自分の案を確かめてもらう', bad: false, n: '顧客への質問は、窓口になる人を通す。' },
  { d: '11/27', at: 2, w: '顧客に質問を送る。12/4 までに返事がほしいと伝える', bad: false, n: 'ここでボールは顧客に移る。一覧の状態は「対応中」のままに見える。' },
  { d: '12/8', at: 2, w: '返事がないまま、期限を 4 日過ぎた', bad: true, n: '止まっているのに、だれも困っていないように見える。渡した側が、次に確かめる日を決めておく。' },
  { d: '12/8', at: 0, w: '電話で確かめる。「沖縄本島も含む」と返事をもらう', bad: false, n: 'ボールが戻ってきた。設計書とテスト仕様書を直して、完了にする。' }
]
const n = ref(0)
const s = computed(() => steps[n.value])
const X = (i: number) => 120 + i * 220
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>場面</span>
      <div class="fx-seg" role="radiogroup" aria-label="課題の進む場面">
        <button v-for="(x, i) in steps" :key="i" role="radio" :aria-checked="n === i" @click="n = i">{{ ['気づく', '相談する', '質問を送る', '返事がない', '確かめる'][i] }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 170" role="img" aria-label="課題のボールを、今だれが持っているか">
      <line class="line dash" :x1="X(0)" :x2="X(2)" y1="52" y2="52" />
      <g v-for="(p, i) in people" :key="p">
        <circle class="box" :class="s.at === i ? (s.bad ? 'bad' : 'accent') : ''" :cx="X(i)" cy="52" r="34" />
        <text class="t-mid" :class="s.at === i ? 't-strong' : ''" :x="X(i)" y="52">{{ p }}</text>
        <circle v-if="s.at === i" class="box" :class="s.bad ? 'bad' : 'good'" :cx="X(i) + 34" cy="24" r="11" />
      </g>
      <rect class="box" :class="s.bad ? 'bad' : ''" x="20" y="108" width="640" height="46" rx="6" />
      <text class="t-strong" x="36" y="131">{{ s.d }}</text>
      <text x="92" y="131">{{ s.w }}</text>
    </svg>
    <p class="fx-note">{{ s.n }}</p>
  </div>
</template>
