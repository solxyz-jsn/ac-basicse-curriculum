<script setup lang="ts">
// html-css/04:白い背景に置いた文字の色と、コントラスト比
// 比は samples/html-css/04/check.out。この図は色そのものが題材なので、見本の部分だけ色を直接指定し、背景も白に固定する
import { computed, ref } from 'vue'

const colors = [
  { c: '#999999', r: 2.84 },
  { c: '#777777', r: 4.47 },
  { c: '#767676', r: 4.54 },
  { c: '#595959', r: 7.0 }
]
const n = ref(0)
const d = computed(() => colors[n.value])
const ok = computed(() => d.value.r >= 4.5)
const X = (r: number) => 300 + (r - 1) * 44
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>文字の色</span>
      <div class="fx-seg" role="radiogroup" aria-label="文字の色">
        <button v-for="(x, i) in colors" :key="x.c" role="radio" :aria-checked="n === i" @click="n = i">{{ x.c }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 120" role="img" aria-label="白い背景に置いた文字の見本と、コントラスト比">
      <rect x="20" y="16" width="240" height="84" rx="6" style="fill: #ffffff; stroke: #767676" />
      <text x="36" y="46" :style="{ fill: d.c, fontSize: '16px' }">1 以上の整数</text>
      <text x="36" y="74" :style="{ fill: d.c, fontSize: '13px' }">半角で入力してください</text>
      <line class="line" x1="300" x2="652" y1="62" y2="62" />
      <line class="line accent" :x1="X(4.5)" :x2="X(4.5)" y1="46" y2="78" />
      <text class="t-sub t-accent t-mid" :x="X(4.5)" y="92">基準 4.5</text>
      <text class="t-sub" x="300" y="92">1(同じ色)</text>
      <circle :cx="X(d.r)" cy="62" r="7" :style="{ fill: ok ? 'var(--fx-good-line)' : 'var(--fx-bad-line)' }" />
      <text class="t-strong t-mid" :class="ok ? 't-good' : 't-bad'" :x="X(d.r)" y="32">{{ d.r.toFixed(2) }} {{ ok ? '足りる' : '足りない' }}</text>
    </svg>
    <p class="fx-note">{{ ['薄い灰色の説明文は、業務画面でよく見る。明るい事務所や古い画面、年齢の高い利用者には読みにくい。', '見た目ではほとんど違いが分からないが、基準にわずかに届かない。', '白い背景で基準を満たす、ほぼ一番薄い灰色。', '余裕をもって満たす。説明文の色として使いやすい。'][n] }}</p>
  </div>
</template>
