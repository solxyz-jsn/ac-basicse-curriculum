<script setup lang="ts">
// js/02:遅い検索の結果が、後から来て上書きする
// 表示の変わり方は samples/js/02/check.out。「青葉」は 0.6 秒、「若松」は 0.1 秒で返る練習用サーバー
import { ref } from 'vue'

const abort = ref(false)
const X = (t: number) => 130 + t * 620
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>前の検索</span>
      <div class="fx-seg" role="radiogroup" aria-label="前の検索の扱い">
        <button role="radio" :aria-checked="!abort" @click="abort = false">そのまま</button>
        <button role="radio" :aria-checked="abort" @click="abort = true">abort でやめる</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 196" role="img" aria-label="青葉と若松を続けて検索したとき、届く時刻と、画面に出ている結果">
      <text class="t-sub" x="20" y="35">1. 青葉を検索</text>
      <rect class="box" :class="abort ? '' : 'bad'" :x="X(0)" y="22" :width="abort ? 16 : 372" height="26" rx="4" />
      <text v-if="abort" class="t-sub" :x="X(0) + 26" y="35">やめた</text>
      <text v-else class="t-sub" :x="X(0) + 12" y="35">0.6 秒かかる</text>
      <text class="t-sub" x="20" y="75">2. 若松を検索</text>
      <rect class="box good" :x="X(0.02)" y="62" width="62" height="26" rx="4" />
      <text class="t-sub" :x="X(0.02) + 74" y="75">0.1 秒で届く</text>
      <line class="line" :x1="X(0)" :x2="X(0.8)" y1="104" y2="104" />
      <g v-for="t in [0, 0.2, 0.4, 0.6, 0.8]" :key="t">
        <line class="line" :x1="X(t)" :x2="X(t)" y1="104" y2="109" />
        <text class="t-sub t-mid" :x="X(t)" y="119">{{ t.toFixed(1) }} 秒</text>
      </g>
      <text class="t-strong" x="20" y="156">画面の一覧</text>
      <rect class="box good" :x="X(0.12)" y="138" :width="abort ? X(0.82) - X(0.12) : X(0.6) - X(0.12)" height="36" rx="4" />
      <text class="t-strong t-good" :x="X(0.12) + 12" y="156">A002 若松工業</text>
      <template v-if="!abort">
        <rect class="box bad" :x="X(0.6)" y="138" :width="X(0.82) - X(0.6)" height="36" rx="4" />
        <text class="t-strong t-bad" :x="X(0.6) + 12" y="156">青葉商事に戻る</text>
      </template>
    </svg>
    <p class="fx-note">{{ abort ? '新しい検索を始めるときに、前の検索をやめる。古い結果は、届いても使われない。' : '検索欄には「若松」と出ているのに、一覧は青葉商事になる。送った順に届くとは限らないため。手元の速い環境では、まず起きない。' }}</p>
  </div>
</template>
