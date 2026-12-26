<script setup lang="ts">
// req/03 全体像:samples/req/03/requirements.csv の N-01、F-04、F-02 をもとにした例
import { computed, ref } from 'vue'

const cases = [
  { b: 'すぐに表示する', who: [['営業', '1 秒くらい'], ['開発', '10 秒以内なら'], ['試験', '確かめられない']], ok: '返品 5 万件から検索し、3 秒以内に最初の 50 件を出す', n: '「3 秒」だけでも足りない。何件の中から、何件を出すときかまで書いて、初めて試験できる。' },
  { b: '理由などを登録できる', who: [['営業', '写真も付く'], ['開発', '理由の 1 項目'], ['試験', '項目が分からない']], ok: '理由(5 つから選ぶ)、数量、メモ(200 字まで)を登録できる', n: '「など」は、後で「それも入っていると思っていた」になる。項目を全部書くと、写真の話が今出てくる。' },
  { b: '期限を過ぎたら承認', who: [['営業', '14 日目は大丈夫'], ['開発', '14 日目から承認'], ['試験', '境目をどちらで試す?']], ok: '納品日を 1 日目とし、15 日目から課長の承認を必要とする', n: '数字があっても、数え始めの日と、境目の日が決まっていない。業務の人は、ふだん意識していない。' }
]
const n = ref(0)
const c = computed(() => cases[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>はじめの要件</span>
      <div class="fx-seg" role="radiogroup" aria-label="あいまいな要件の例">
        <button v-for="(k, i) in cases" :key="k.b" role="radio" :aria-checked="n === i" @click="n = i">{{ k.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 166" role="img" aria-label="同じ要件を 3 人がどう受け取ったかと、書き直した要件">
      <text class="t-sub" x="16" y="14">3 人の頭の中</text>
      <g v-for="([w, t], i) in c.who" :key="w">
        <rect class="box bad" :x="16 + i * 220" y="28" width="208" height="56" rx="8" />
        <text class="t-sub" :x="30 + i * 220" y="46">{{ w }}</text>
        <text :x="30 + i * 220" y="68">{{ t }}</text>
      </g>
      <text class="t-sub" x="16" y="104">書き直した要件</text>
      <rect class="box good" x="16" y="116" width="648" height="40" rx="8" />
      <text class="t-strong" x="30" y="136">{{ c.ok }}</text>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
