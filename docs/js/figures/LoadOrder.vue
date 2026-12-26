<script setup lang="ts">
// js/03:script をいつ動かすか。head に書いたとき、見出し(h1)が見つかるか
// 結果は samples/js/03/check.out の「動いた順番」
import { computed, ref } from 'vue'

const kinds = [
  { b: '何も付けない', early: true, note: 'HTML を読むのを止めて、その場で動く。まだ body を読んでいないので、部品が見つからない。' },
  { b: 'defer', early: false, note: 'HTML を読み終えてから、書いた順に動く。部品が見つかる。' },
  { b: 'type="module"', early: false, note: '何も付けなくても、defer と同じ時点で動く。' }
]
const n = ref(0)
const k = computed(() => kinds[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>script の書き方</span>
      <div class="fx-seg" role="radiogroup" aria-label="script の書き方">
        <button v-for="(x, i) in kinds" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 130" role="img" aria-label="HTML を読む流れの中で、script が動く時点">
      <text class="t-sub" x="20" y="35">HTML を読む</text>
      <rect class="box" x="130" y="20" width="110" height="30" rx="4" />
      <text class="t-mono t-mid" x="185" y="35">head</text>
      <rect class="box" :x="k.early ? 372 : 250" y="20" width="160" height="30" rx="4" />
      <text class="t-mono t-mid" :x="k.early ? 452 : 330" y="35">body(h1)</text>
      <text class="t-sub" x="20" y="83">script が動く</text>
      <rect class="box" :class="k.early ? 'bad' : 'good'" :x="k.early ? 250 : 420" y="68" width="112" height="30" rx="4" />
      <text class="t-mid" :x="k.early ? 306 : 476" y="83">script</text>
      <line class="line dash" :x1="k.early ? 250 : 420" :x2="k.early ? 250 : 420" y1="14" y2="104" />
      <text class="t-strong" :class="k.early ? 't-bad' : 't-good'" x="130" y="118">{{ k.early ? 'h1 は、まだない' : 'h1 が見つかる' }}</text>
    </svg>
    <p class="fx-note">{{ k.note }}</p>
  </div>
</template>
