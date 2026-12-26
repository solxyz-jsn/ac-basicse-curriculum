<script setup lang="ts">
// cs/01 全体像:数も文字も、0 と 1 の並び。1 バイトは 8 ビット
// 2進・16進の表記は samples/cs/01 の結果と同じ計算(toString(2)、toString(16))
import { computed, ref } from 'vue'

const values = [10, 65, 255]
const v = ref(65)
const bits = computed(() => v.value.toString(2).padStart(8, '0').split(''))
const hex = computed(() => v.value.toString(16).toUpperCase().padStart(2, '0'))
const sum = computed(() => bits.value.map((b, i) => b === '1' ? 2 ** (7 - i) : 0).filter(Boolean).join(' + '))
const note: Record<number, string> = {
  10: '1 のところの重みを足すと、10進の数になる。',
  65: '同じ 41 というバイトを、数として読めば 65、文字として読めば A になる。どう読むかは、読む側が決める。',
  255: '1 バイトで表せるいちばん大きな数。これより大きな数や、日本語の文字には、2 バイト以上を使う。'
}
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>10進の数</span>
      <div class="fx-seg" role="radiogroup" aria-label="10進の数">
        <button v-for="x in values" :key="x" role="radio" :aria-checked="v === x" @click="v = x">{{ x }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 196" role="img" aria-label="選んだ数を、8 個のビットと 16進で表したもの">
      <text class="t-sub" x="20" y="18">重み</text>
      <text class="t-sub" x="20" y="54">ビット</text>
      <g v-for="(b, i) in bits" :key="i">
        <text class="t-sub t-mid" :x="126 + i * 68 + (i > 3 ? 14 : 0)" y="18">{{ 2 ** (7 - i) }}</text>
        <rect class="box" :class="b === '1' ? 'accent' : ''" :x="98 + i * 68 + (i > 3 ? 14 : 0)" y="34" width="56" height="40" rx="5" />
        <text class="t-mono t-mid" :x="126 + i * 68 + (i > 3 ? 14 : 0)" y="54">{{ b }}</text>
      </g>
      <text class="t-sub" x="20" y="112">16進</text>
      <g v-for="i in 2" :key="i">
        <path class="line" :d="`M${98 + (i - 1) * 286} 80 v 6 h 260 v -6`" />
        <text class="t-strong t-mid" :x="228 + (i - 1) * 286" y="112">{{ hex[i - 1] }}</text>
      </g>
      <rect class="box" x="20" y="136" width="640" height="46" rx="6" />
      <text x="34" y="159">{{ sum }} = {{ v }}</text>
      <text class="t-mono t-end" x="646" y="159">16進 {{ hex }}{{ v === 65 ? ' / 文字なら A' : '' }}</text>
    </svg>
    <p class="fx-note">{{ note[v] }}</p>
  </div>
</template>
