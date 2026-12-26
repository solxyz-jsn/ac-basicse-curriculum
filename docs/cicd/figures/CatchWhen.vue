<script setup lang="ts">
// cicd/01 全体像:「以上」と「より大きい」のまちがいに、いつ気づくか
// CI の失敗の内容は samples/cicd/01/run.out。ほかの場面は、流れを示すための例(日数は書かない)
import { computed, ref } from 'vue'

const cases = [
  { b: 'CI がない', at: 4, who: '利用者', n: 'テストはあった。動かし忘れただけ。5,000 円ちょうどの注文で、送料 600 円を取ってしまい、返金の作業になる。' },
  { b: 'main でだけ動く', at: 2, who: 'チーム全員', n: '取り込んだ後で赤くなる。main から作業を始めた人も、同じまちがいを持っていく。' },
  { b: 'PR で動く', at: 1, who: '書いた本人', n: '「expected: <0> but was: <600>」と出る。まだ、だれにも迷惑をかけていない。直して push し直すだけ。' }
]
const steps = ['書く', 'PR を出す', 'main に取り込む', '検証の環境', '本番']
const n = ref(0)
const c = computed(() => cases[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>確かめ方</span>
      <div class="fx-seg" role="radiogroup" aria-label="確かめ方">
        <button v-for="(x, i) in cases" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 160" role="img" aria-label="書いてから本番までの流れと、まちがいに気づいた所">
      <g v-for="(s, i) in steps" :key="s">
        <path v-if="i > 0" class="line" :class="i <= c.at ? 'bad' : 'dash'" :d="`M${130 + (i - 1) * 137} 38 h 23 m -7 -5 l 7 5 l -7 5`" />
        <rect class="box" :class="i === c.at ? 'accent' : i < c.at ? 'bad' : 'dash'" :x="12 + i * 137" y="16" width="112" height="44" rx="6" />
        <text class="t-mid" :class="i === c.at ? 't-strong t-accent' : i < c.at ? 't-bad' : 't-sub'" style="font-size: 13px" :x="68 + i * 137" y="38">{{ s }}</text>
      </g>
      <text class="t-mid t-strong t-accent" :x="Math.min(68 + c.at * 137, 610)" y="80">ここで気づく</text>
      <rect class="box" :class="n === 2 ? 'good' : 'bad'" x="12" y="104" width="656" height="42" rx="6" />
      <text class="t-sub" x="30" y="125">気づく人</text>
      <text class="t-strong" :class="n === 2 ? 't-good' : 't-bad'" x="110" y="125">{{ c.who }}</text>
      <text class="t-end" :class="n === 2 ? 't-good' : 't-bad'" x="650" y="125">まちがいが通り過ぎた段階: {{ c.at }}</text>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
