<script setup lang="ts">
// jvm/04 全体像:受注一覧の内訳。samples/jvm/04/Main.java の実測(2026年12月)を 10 ミリ秒単位に丸めた
import { computed, ref } from 'vue'

const cases = [
  { b: '直す前', q: 150, w: 220, n: 'CPU はほとんど使っていない。時間の 6 割は、バッチが持っている鍵を待っている。CPU 使用率のグラフからは、これが見えない。' },
  { b: '問い合わせを 1 回に', q: 30, w: 320, n: '問い合わせを 5 回から 1 回に減らしたのに、画面は 20 ミリ秒しか速くならない。その分、鍵を長く待つだけだった。' },
  { b: '鍵の待ちをなくす', q: 150, w: 0, n: '画面とバッチで同じ鍵を使うのをやめる(計算上の値)。先に直すべきは、こちらだった。' }
]
const n = ref(0)
const c = computed(() => cases[n.value])
const x = (ms: number) => 130 + ms * 1.25
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>受注一覧の画面</span>
      <div class="fx-seg" role="radiogroup" aria-label="改善の内容">
        <button v-for="(k, i) in cases" :key="k.b" role="radio" :aria-checked="n === i" @click="n = i">{{ k.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 176" role="img" aria-label="画面のスレッドとバッチのスレッドが、何に時間を使ったか">
      <line class="line accent" :x1="x(c.q + c.w)" :x2="x(c.q + c.w)" y1="6" y2="124" />
      <text class="t-strong" x="16" y="34">画面</text>
      <rect v-for="i in (c.q === 30 ? 1 : 5)" :key="i" class="box accent" :x="x((i - 1) * 30)" y="14" width="36" height="40" rx="3" />
      <rect v-if="c.w" class="box bad" :x="x(c.q)" y="14" :width="c.w * 1.25" height="40" rx="4" />
      <text v-if="c.w" class="t-mid t-bad" :x="x(c.q + c.w / 2)" y="34">鍵を待つ {{ c.w }} ミリ秒</text>
      <text class="t-strong" x="16" y="92">バッチ</text>
      <rect class="box" :x="x(-10)" y="72" width="500" height="40" rx="4" />
      <text class="t-mid halo" :x="x(190)" y="92">鍵を持って、帳票を印刷 400 ミリ秒</text>
      <text class="t-strong t-accent t-mid" :x="x(c.q + c.w)" y="136">{{ n === 2 ? '約 ' : '' }}{{ c.q + c.w }} ミリ秒</text>
      <rect class="box accent" x="16" y="154" width="14" height="14" rx="3" />
      <text class="t-sub" x="38" y="161">得意先の問い合わせ 1 回(30 ミリ秒)</text>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
