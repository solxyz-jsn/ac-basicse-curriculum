<script setup lang="ts">
// deps/03 全体像:4 つの部品の判断。範囲は OSV で確かめた値、結果は samples/deps/03/run.out
import { computed, ref } from 'vue'

const cases = [
  { b: 'log4j-core 2.14.1', cve: 'CVE-2021-44228', hit: '2.15.0 より前 → 当たる', reach: 'ログに、利用者の入力を書いている', r: 1, ans: '今日、動く', cls: 'bad', n: '入力した文字がログに書かれるだけで、外のプログラムを動かされる。直した版に上げるまで、届く道をふさぐ。' },
  { b: 'commons-text 1.9', cve: 'CVE-2022-42889', hit: '1.10.0 より前 → 当たる', reach: '決まった文だけを渡している', r: 0, ans: '期限を決めて見送る', cls: 'accent', n: '同じくらい重い欠陥だが、外からの文字が届かない。根拠と期限を書いて、次の更新で上げる。' },
  { b: 'commons-collections 3.2.2', cve: 'CVE-2015-7501', hit: '3.2.2 より前 → 当たらない', reach: '調べなくてよい', r: -1, ans: '何もしない', cls: 'good', n: 'ちょうど直した版。版の比べ方を間違えると、ここで余計な作業が生まれる。' }
]
const n = ref(1)
const c = computed(() => cases[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>部品</span>
      <div class="fx-seg" role="radiogroup" aria-label="部品">
        <button v-for="(x, i) in cases" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 190" role="img" aria-label="版が当たるか、外から届くか、どうするか、の 3 段の判断">
      <text class="t-mono" x="12" y="16">{{ c.cve }}</text>
      <g>
        <rect class="box" :class="n === 2 ? 'good' : 'bad'" x="12" y="36" width="656" height="38" rx="6" />
        <text class="t-strong" x="28" y="55">1 版が当たるか</text>
        <text class="t-end" :class="n === 2 ? 't-good' : 't-bad'" x="652" y="55">{{ c.hit }}</text>
        <rect class="box" :class="c.r === 1 ? 'bad' : c.r === 0 ? 'good' : 'dash'" x="12" y="88" width="656" height="38" rx="6" />
        <text class="t-strong" :class="c.r < 0 ? 't-sub' : ''" x="28" y="107">2 外からの文字が届くか</text>
        <text class="t-end" :class="c.r === 1 ? 't-bad' : c.r === 0 ? 't-good' : 't-sub'" x="652" y="107">{{ c.reach }}</text>
        <rect class="box" :class="c.cls" x="12" y="144" width="656" height="38" rx="6" />
        <text class="t-strong" x="28" y="163">3 どうするか</text>
        <text class="t-end t-strong" :class="'t-' + c.cls" x="652" y="163">{{ c.ans }}</text>
      </g>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
