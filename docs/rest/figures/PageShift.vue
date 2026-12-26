<script setup lang="ts">
// rest/04 全体像:1 ページ目の後に 6 が増えたとき。結果は samples/rest/04 の page.out と cursor.out
import { computed, ref } from 'vue'

const cursor = ref(false)
const before = [5, 4, 3, 2, 1]
const after = [6, 5, 4, 3, 2, 1]
const second = computed(() => cursor.value ? [3, 2] : [4, 3])
const cls = (i: number) => second.value.includes(i) ? (i === 4 ? 'bad' : 'good') : ''
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>方式</span>
      <div class="fx-seg" role="radiogroup" aria-label="ページングの方式">
        <button role="radio" :aria-checked="!cursor" @click="cursor = false">ページ番号(page=2)</button>
        <button role="radio" :aria-checked="cursor" @click="cursor = true">続きの印(4 の次から)</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 206" role="img" aria-label="お知らせの並びと、1 ページ目と 2 ページ目に入る範囲">
      <text class="t-sub" x="20" y="38">1 ページ目のとき</text>
      <g v-for="(v, i) in before" :key="'b' + v">
        <rect class="box" :class="i < 2 ? 'accent' : ''" :x="240 + i * 70" y="16" width="60" height="44" rx="6" />
        <text class="t-strong t-mid" :class="i < 2 ? 't-accent' : ''" :x="270 + i * 70" y="38">{{ v }}</text>
      </g>
      <text class="t-sub" x="20" y="110">2 ページ目のとき</text>
      <text class="t-accent t-mid" x="200" y="78">増えた</text>
      <g v-for="(v, i) in after" :key="'a' + v">
        <rect class="box" :class="cls(v)" :x="170 + i * 70" y="88" width="60" height="44" rx="6" />
        <text class="t-strong t-mid" :class="cls(v) ? 't-' + cls(v) : ''" :x="200 + i * 70" y="110">{{ v }}</text>
      </g>
      <path class="line" :class="cursor ? 'good' : 'bad'" :d="cursor ? 'M380 138 V 146 H 510 V 138' : 'M310 138 V 146 H 440 V 138'" />
      <rect class="box" :class="cursor ? 'good' : 'bad'" x="20" y="160" width="640" height="38" rx="6" />
      <text class="t-strong" :class="cursor ? 't-good' : 't-bad'" x="36" y="179">{{ cursor ? '3 と 2 が返る。重なりも、漏れもない' : '4 と 3 が返る。4 は、もう見た' }}</text>
    </svg>
    <p class="fx-note">{{ cursor ? '「4 より古いもの」と指定しているので、前に何が増えても変わらない。6 は、最初から見直したときに出る。' : '「前から 3 件目と 4 件目」と指定しているので、前に増えた分だけずれる。逆に、前のものが消えると、見ていないものが抜ける。' }}</p>
  </div>
</template>
