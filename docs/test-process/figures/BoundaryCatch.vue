<script setup lang="ts">
// test-process/03 全体像:実装の間違い方ごとに、NG になる値を計算して示す。正しい仕様は samples/test-process/02 と同じ
import { computed, ref } from 'vue'

const correct = (x: number) => x <= 0 ? 'エラー' : x >= 10000 ? '0 円' : '800 円'
const impls = [
  { b: '正しい実装', code: 'total >= 10000', f: correct, n: 'すべての値で、期待と同じになる。' },
  { b: '「より大きい」にした', code: 'total > 10000', f: (x: number) => x <= 0 ? 'エラー' : x > 10000 ? '0 円' : '800 円', n: '見つけられるのは 10,000 円ちょうどだけ。20,000 円をいくら試しても気づけない。' },
  { b: '境目を 1 ずらした', code: 'total >= 9999', f: (x: number) => x <= 0 ? 'エラー' : x >= 9999 ? '0 円' : '800 円', n: '今度は 9,999 円だけが見つける。境目の両側を試すのは、このため。' },
  { b: '0 円を通した', code: 'total < 0 だけをエラーに', f: (x: number) => x < 0 ? 'エラー' : x >= 10000 ? '0 円' : '800 円', n: '受け付けない側の端、0 円だけが見つける。受け付ける値だけを試していると見逃す。' }
]
const vals = [0, 1, 9999, 10000, 20000]
const n = ref(1)
const m = computed(() => impls[n.value])
const fmt = (x: number) => x.toLocaleString('en-US') + ' 円'
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>実装</span>
      <div class="fx-seg" role="radiogroup" aria-label="実装の間違い方">
        <button v-for="(x, i) in impls" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 190" role="img" aria-label="5 つの値について、期待する送料と、選んだ実装の結果">
      <rect class="box" x="90" y="8" width="112" height="24" rx="3" />
      <text class="t-sub t-mid" x="146" y="20">エラー</text>
      <rect class="box" x="206" y="8" width="226" height="24" rx="3" />
      <text class="t-sub t-mid" x="319" y="20">800 円のまとまり</text>
      <rect class="box" x="436" y="8" width="226" height="24" rx="3" />
      <text class="t-sub t-mid" x="549" y="20">0 円のまとまり</text>
      <text class="t-sub" x="20" y="56">値</text>
      <text class="t-sub" x="20" y="92">期待</text>
      <text class="t-sub" x="20" y="134">実際</text>
      <g v-for="(v, i) in vals" :key="v">
        <text class="t-strong t-mid" :x="146 + i * 115" y="56">{{ fmt(v) }}</text>
        <text class="t-mid" :x="146 + i * 115" y="92">{{ correct(v) }}</text>
        <rect class="box" :class="m.f(v) === correct(v) ? '' : 'bad'" :x="92 + i * 115" y="114" width="108" height="40" rx="5" />
        <text class="t-mid" :class="m.f(v) === correct(v) ? '' : 't-strong t-bad'" :x="146 + i * 115" y="134">{{ m.f(v) }}{{ m.f(v) === correct(v) ? '' : ' NG' }}</text>
      </g>
      <text class="t-mono" x="20" y="176">{{ m.code }}</text>
    </svg>
    <p class="fx-note">{{ m.n }}</p>
  </div>
</template>
