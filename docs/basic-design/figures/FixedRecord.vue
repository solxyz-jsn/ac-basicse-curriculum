<script setup lang="ts">
// basic-design/02 全体像:固定長の 1 件。値と長さは samples/basic-design/02/expected.txt
import { computed, ref } from 'vue'

const W = 640 / 46
const cells = [{ n: '得意先コード', s: 0, l: 5 }, { n: '得意先名', s: 5, l: 20 }, { n: '受注日', s: 25, l: 8 }, { n: '金額', s: 33, l: 9 }]
const modes = [
  { b: '20 バイトと読んだ', parts: [{ t: 'C0001', s: 0, l: 5 }, { t: '青葉商事 + 空白 12', s: 5, l: 20 }, { t: '20261208', s: 25, l: 8 }, { t: '000012000', s: 33, l: 9 }],
    read: ['C0001', '青葉商事', '20261208', '000012000'], ok: true, r: '12,000 円', n: '「青葉商事」は Shift_JIS で 8 バイト。残りの 12 バイトを、空白で埋める。' },
  { b: '20 文字と読んだ', parts: [{ t: 'C0001', s: 0, l: 5 }, { t: '青葉商事 + 空白 16', s: 5, l: 24 }, { t: '20261208', s: 29, l: 8 }, { t: '000012000', s: 37, l: 9 }],
    read: ['C0001', '青葉商事', '    2026', '120800001'], ok: false, r: '120,800,001 円', n: '4 文字 + 空白 16 で 20 文字。バイト数は 24 になり、後ろが 4 つずつずれた。金額は、数値として正しいので、エラーにならない。' }
]
const n = ref(1)
const m = computed(() => modes[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>相手は「20 桁」を</span>
      <div class="fx-seg" role="radiogroup" aria-label="相手の読み方">
        <button v-for="(x, i) in modes" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 206" role="img" aria-label="相手が書いた 1 件と、こちらが読む位置、読んだ値">
      <text class="t-sub" x="20" y="12">相手が書いたもの</text>
      <g v-for="(p, i) in m.parts" :key="i">
        <rect class="box" :class="i === 3 ? 'accent' : ''" :x="20 + p.s * W" y="24" :width="p.l * W - 2" height="36" rx="3" />
        <text class="t-mono t-mid" :class="i === 3 ? 't-accent' : ''" style="font-size: 13px" :x="20 + p.s * W + p.l * W / 2 - 1" y="42">{{ p.t }}</text>
      </g>
      <g v-for="(c, i) in cells" :key="c.n">
        <path class="line dash" :d="`M${19 + c.s * W} 64 V 92`" />
        <rect class="box" :class="i < 2 ? '' : m.ok ? 'good' : 'bad'" :x="20 + c.s * W" y="96" :width="c.l * W - 2" height="50" rx="3" />
        <text class="t-sub t-mid" style="font-size: 12px" :x="20 + c.s * W + c.l * W / 2 - 1" y="110">{{ i === 0 ? 'コード' : c.n }}</text>
        <text class="t-mono t-mid" :class="i < 2 ? '' : m.ok ? 't-good' : 't-bad'" style="font-size: 13px" :x="20 + c.s * W + c.l * W / 2 - 1" y="131">{{ m.read[i] }}</text>
      </g>
      <text class="t-sub" x="616" y="121">読む位置</text>
      <rect class="box" :class="m.ok ? 'good' : 'bad'" x="20" y="162" width="640" height="38" rx="6" />
      <text class="t-strong" :class="m.ok ? 't-good' : 't-bad'" x="36" y="181">こちらに入る金額: {{ m.r }}</text>
    </svg>
    <p class="fx-note">{{ m.n }}</p>
  </div>
</template>
