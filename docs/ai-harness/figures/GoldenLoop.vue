<script setup lang="ts">
// ai-harness/04 全体像:samples/ai-harness/04/expected.txt
import { computed, ref } from 'vue'

const tries = [
  { b: '案 1', diff: 120, ex: '県 47、10,000 円: 古い 1,320、新しい 0', give: '「47 は、無料にならない」', n: '読みやすく、もっともらしいコードだった。古い計算の「47 だけ除く」という条件が落ちていた。' },
  { b: '案 2', diff: 80, ex: '県 13、11 kg: 古い 940、新しい 941', give: '「端数は切り捨て」', n: '1 円の違い。目で読むレビューでは、まず見つからない。10 kg を超える荷物だけで起きる。' },
  { b: '案 3', diff: 0, ex: '違いなし', give: '人のレビューへ', n: '比べた 360 件では、違いがなくなった。比べていない値(負の重さ、ない県)は、まだ分からない。' }
]
const n = ref(0)
const c = computed(() => tries[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>新しい計算</span>
      <div class="fx-seg" role="radiogroup" aria-label="新しい計算の案">
        <button v-for="(k, i) in tries" :key="k.b" role="radio" :aria-checked="n === i" @click="n = i">{{ k.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 186" role="img" aria-label="同じ入力を古い計算と新しい計算に入れ、答えを比べる流れ">
      <rect class="box" x="16" y="42" width="104" height="54" rx="6" /><text class="t-mid" x="68" y="60">同じ入力</text><text class="t-sub t-mid" x="68" y="80">360 件</text>
      <path class="line" d="M126 60 L 170 38 m -9 0 l 9 0 l -5 8" /><path class="line" d="M126 78 L 170 100 m -5 -8 l 5 8 l -9 0" />
      <rect class="box" x="178" y="16" width="170" height="40" rx="6" /><text class="t-mid" x="263" y="36">古い計算(正とする)</text>
      <rect class="box accent" x="178" y="82" width="170" height="40" rx="6" /><text class="t-mid" x="263" y="102">新しい計算({{ c.b }})</text>
      <path class="line" d="M354 38 L 398 60 m -5 -8 l 5 8 l -9 0" /><path class="line" d="M354 100 L 398 78 m -9 0 l 9 0 l -5 8" />
      <rect class="box" :class="c.diff ? 'bad' : 'good'" x="406" y="42" width="258" height="54" rx="6" />
      <text class="t-strong t-mid" x="535" y="60">違い {{ c.diff }} 件</text><text class="t-sub t-mid" x="535" y="80">{{ c.ex }}</text>
      <path v-if="c.diff" class="line dash" d="M535 100 V 144 H 263 V 128 m -5 7 l 5 -7 l 5 7" />
      <text class="t-strong" :class="c.diff ? 't-bad' : 't-good'" x="16" y="170">次に渡すもの: {{ c.give }}</text>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
