<script setup lang="ts">
// rdbms/04 全体像:書いている途中の行を読む。待つ動きは samples/rdbms/04/reader.out、NOLOCK は公式の説明(確定していない値を読む)から
import { computed, ref } from 'vue'

const ways = [
  { b: 'はじめの設定', x: 250, w: 270, t: '待つ', v: '10 個', c: 'accent', n: '正しい値が見えるが、A さんの処理が 10 分なら、画面も 10 分固まる。' },
  { b: 'READ_COMMITTED_SNAPSHOT', x: 250, w: 0, t: '', v: '10 個', c: 'good', n: '取っておいた、前の確定した値を読む。待たない。Oracle と PostgreSQL は、はじめからこの動き。' },
  { b: 'NOLOCK', x: 250, w: 0, t: '', v: '7 個', c: 'bad', n: '待たないが、確定していない値を読んだ。この 7 個は、後で取り消され、どこにも残らない。' }
]
const n = ref(0)
const w = computed(() => ways[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>B さんの読み方</span>
      <div class="fx-seg" role="radiogroup" aria-label="B さんの読み方">
        <button v-for="(x, i) in ways" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 190" role="img" aria-label="A さんの更新と取り消し、B さんの読み取りを、時間の順に並べた図">
      <text class="t-strong" x="20" y="36">A さん</text>
      <rect class="box" x="110" y="16" width="410" height="40" rx="4" />
      <text x="124" y="36">10 → 7 に変えた(まだ確定していない)</text>
      <rect class="box bad" x="530" y="16" width="130" height="40" rx="4" />
      <text class="t-mid t-bad" x="595" y="36">取り消し。10</text>
      <text class="t-strong" x="20" y="106">B さん</text>
      <path class="line dash" d="M250 60 V 80" />
      <text class="t-sub t-end" x="240" y="72">ここで読む</text>
      <template v-if="w.w">
        <rect class="box dash" x="250" y="86" :width="w.w" height="40" rx="4" />
        <text class="t-mid t-sub" x="385" y="106">待っている</text>
      </template>
      <rect class="box" :class="w.c" :x="w.w ? 530 : 250" y="86" width="130" height="40" rx="4" />
      <text class="t-strong t-mid" :class="'t-' + w.c" :x="w.w ? 595 : 315" y="106">{{ w.v }}</text>
      <path class="line" d="M110 160 H 660 m -8 -5 l 8 5 l -8 5" />
      <text class="t-sub" x="20" y="160">時間</text>
      <text class="t-sub" x="110" y="178">B さんが見た値: {{ w.v }}{{ n === 0 ? '(待った後)' : n === 1 ? '(すぐに)' : '(すぐに。でも、なかったことになる値)' }}</text>
    </svg>
    <p class="fx-note">{{ w.n }}</p>
  </div>
</template>
