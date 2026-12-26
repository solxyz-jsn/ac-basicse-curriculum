<script setup lang="ts">
// cs/03:「1 文字」の数え方は、数えるものによって違う
// 値は samples/cs/03/expected.txt と、Java 21 の getBytes(UTF_8).length
import { computed, ref } from 'vue'

const names = [
  { t: '高橋', b: '高橋', cp: ['高', '橋'], units: ['9AD8', '6A4B'], own: [1, 1], bytes: 6, note: 'よく使う漢字では、数え方の違いが表に出ない。' },
  { t: '𠮷田', b: '𠮷田', cp: ['𠮷', '田'], units: ['D842', 'DFB7', '7530'], own: [2, 1], bytes: 7, note: 'Java の length() は 3。「𠮷」は 2 つ分の箱を使う(サロゲートペア)。1 文字目で切ると、文字が壊れる。' },
  { t: 'が', b: 'か + 濁点', cp: ['か', '゛'], units: ['304B', '3099'], own: [1, 1], bytes: 6, note: '見た目は 1 文字でも、中身は 2 文字。Mac のファイル名などで出てくる。ふつうの「が」と equals で比べると false になる。' }
]
const n = ref(1)
const c = computed(() => names[n.value])
const pos = computed(() => { let at = 0; return c.value.cp.map((t, i) => { const x = at; at += c.value.own[i]; return { t, x, w: c.value.own[i] } }) })
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>名前</span>
      <div class="fx-seg" role="radiogroup" aria-label="数える文字">
        <button v-for="(x, i) in names" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 170" role="img" aria-label="選んだ名前を、文字、char、バイトで数えた結果">
      <text class="t-sub" x="20" y="30">Unicode の文字</text>
      <g v-for="(p, i) in pos" :key="n + '-' + i">
        <rect class="box" :class="p.w > 1 ? 'accent' : ''" :x="170 + p.x * 110" y="10" :width="p.w * 110 - 8" height="40" rx="5" />
        <text class="t-strong t-mid" :x="166 + (p.x + p.w / 2) * 110" y="30">{{ p.t }}</text>
      </g>
      <text class="t-mono t-end" x="660" y="30">codePointCount {{ c.cp.length }}</text>
      <text class="t-sub" x="20" y="84">Java の char</text>
      <g v-for="(u, i) in c.units" :key="u">
        <rect class="box" :x="170 + i * 110" y="64" width="102" height="40" rx="5" />
        <text class="t-mono t-mid" :x="221 + i * 110" y="84">{{ u }}</text>
      </g>
      <text class="t-mono t-end" x="660" y="84">length() {{ c.units.length }}</text>
      <text class="t-sub" x="20" y="138">UTF-8 のバイト</text>
      <rect v-for="i in c.bytes" :key="i" class="box" :x="170 + (i - 1) * 40" y="124" width="34" height="28" rx="3" />
      <text class="t-mono t-end" x="660" y="138">{{ c.bytes }} バイト</text>
    </svg>
    <p class="fx-note">{{ c.note }}</p>
  </div>
</template>
