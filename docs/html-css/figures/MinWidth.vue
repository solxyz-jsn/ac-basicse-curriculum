<script setup lang="ts">
// html-css/02:中に広い表があると、1fr の列は表の幅まで広がり、画面全体がはみ出す
// 値は samples/html-css/02/check.out(画面の幅 952px、表の幅 1200px)
import { ref } from 'vue'

const fixed = ref(false)
const S = 0.46
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>本文の列の指定</span>
      <div class="fx-seg" role="radiogroup" aria-label="本文の列の指定">
        <button role="radio" :aria-checked="!fixed" @click="fixed = false">1fr</button>
        <button role="radio" :aria-checked="fixed" @click="fixed = true">minmax(0, 1fr)</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 190" role="img" aria-label="画面の幅 952px に、幅 1200px の表を入れたときの、本文の幅">
      <rect class="box" x="12" y="30" :width="200 * S" height="118" rx="4" />
      <text class="t-sub" x="22" y="48">メニュー</text>
      <text class="t-mono" x="22" y="68">200</text>
      <rect class="box" :class="fixed ? 'good' : 'bad'" :x="12 + 200 * S" y="30" :width="(fixed ? 752 : 1232) * S" height="118" rx="4" />
      <text class="t-sub" :x="22 + 200 * S" y="48">本文</text>
      <text class="t-mono" :x="22 + 200 * S" y="68">{{ fixed ? 752 : 1232 }}</text>
      <rect class="box accent" :x="12 + 216 * S" y="86" :width="(fixed ? 720 : 1200) * S" height="44" rx="2" />
      <text class="t-strong" :x="24 + 216 * S" y="108">{{ fixed ? '表(1200)。枠の中だけが横に動く' : '表(1200)' }}</text>
      <line class="line accent" :x1="12 + 952 * S" :x2="12 + 952 * S" y1="22" y2="158" />
      <text class="t-sub t-accent t-mid" :x="12 + 952 * S" y="12">画面の右端 952</text>
      <text class="t-strong" :class="fixed ? 't-good' : 't-bad'" x="12" y="176">{{ fixed ? '画面からはみ出さない' : '画面全体が横に動く。検索ボタンも右の外へ出る' }}</text>
    </svg>
    <p class="fx-note">{{ fixed ? '「中身より小さくなってよい」と伝えたので、本文は残りの幅に収まる。' : '1fr は「残りの幅」だが、中身より小さくはならない。表の幅 1200 に引っ張られて、本文が広がった。' }}</p>
  </div>
</template>
