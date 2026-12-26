<script setup lang="ts">
// ai-assist/02 全体像:3 割引の計算。JavaScript の数も Java の double と同じ形式(IEEE 754)なので、samples/ai-assist/02 と同じ値になる
import { computed, ref } from 'vue'

const prices = [100, 1000, 5000, 90, 170, 10000]
const n = ref(0)
const p = computed(() => prices[n.value])
const raw = computed(() => p.value * 0.7)
const actual = computed(() => Math.trunc(raw.value))
const expected = computed(() => Math.floor(p.value * 70 / 100))
const ok = computed(() => actual.value === expected.value)
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>金額</span>
      <div class="fx-seg" role="radiogroup" aria-label="割引前の金額">
        <button v-for="(x, i) in prices" :key="x" role="radio" :aria-checked="n === i" @click="n = i">{{ x }} 円</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 206" role="img" aria-label="3 割引を計算するコードと、途中の値、結果">
      <rect class="box" x="20" y="8" width="640" height="84" rx="6" />
      <text class="t-mono" x="36" y="27">/** 割引後の金額を計算します。1 円未満は切り捨てます。 */</text>
      <text class="t-mono" x="36" y="51">double rate = (100 - percent) / 100.0;</text>
      <text class="t-mono" x="36" y="75">return (int) (price * rate);</text>
      <rect class="box accent" x="20" y="112" width="330" height="50" rx="6" />
      <text class="t-sub" x="34" y="126">掛けた値(double)</text>
      <text class="t-mono" x="34" y="147">{{ raw }}</text>
      <path class="line" d="M354 137 H 386 m -7 -5 l 7 5 l -7 5" />
      <rect class="box" :class="ok ? 'good' : 'bad'" x="392" y="112" width="268" height="50" rx="6" />
      <text class="t-sub" x="406" y="126">切り捨てた結果</text>
      <text class="t-strong" :class="ok ? 't-good' : 't-bad'" x="406" y="147">{{ actual }} 円{{ ok ? '' : '(正しくは ' + expected + ' 円)' }}</text>
      <text class="t-sub" x="20" y="188">コードの見た目は、どの金額でも同じ</text>
    </svg>
    <p class="fx-note">{{ ok ? '正しい。切りのよい金額だけで試していると、このまま採用してしまう。' : '1 円足りない。エラーは出ない。請求書になって初めて、だれかが気づく。' }}</p>
  </div>
</template>
