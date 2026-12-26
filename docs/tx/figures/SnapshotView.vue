<script setup lang="ts">
// tx/02 全体像:A が 2 回に分けて読む。18 と 15 は samples/tx/02 の read_committed.out と repeatable_read.out
import { computed, ref } from 'vue'

const modes = [
  { b: 'READ COMMITTED', osaka: 8, sum: 18, c: 'bad', src: 'そのときの最新', n: '1 つ目は移動の前、2 つ目は移動の後を見た。動いた 3 個を、東京と大阪で 2 回数えている。' },
  { b: 'REPEATABLE READ', osaka: 5, sum: 15, c: 'good', src: '始めたときの状態', n: 'A が始めた時点の DB を、最後まで見続ける。B の移動は、次に始めたときに見える。' }
]
const n = ref(0)
const m = computed(() => modes[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>A の分離レベル</span>
      <div class="fx-seg" role="radiogroup" aria-label="A の分離レベル">
        <button v-for="(x, i) in modes" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 222" role="img" aria-label="DB の中身の変化と、A が読んだ値、合計">
      <text class="t-strong" x="20" y="38">DB</text>
      <rect class="box" x="90" y="12" width="230" height="52" rx="6" />
      <text class="t-mid" x="205" y="28">東京 10 / 大阪 5</text>
      <text class="t-sub t-mid" x="205" y="48">合計 15</text>
      <path class="line accent" d="M324 38 H 382 m -8 -6 l 8 6 l -8 6" />
      <text class="t-accent t-mid" x="353" y="24">B が移動</text>
      <rect class="box" x="390" y="12" width="230" height="52" rx="6" />
      <text class="t-mid" x="505" y="28">東京 7 / 大阪 8</text>
      <text class="t-sub t-mid" x="505" y="48">合計 15</text>
      <text class="t-strong" x="20" y="126">A</text>
      <path class="line" d="M205 68 V 96 m -5 -7 l 5 7 l 5 -7" />
      <rect class="box" x="130" y="102" width="150" height="46" rx="6" />
      <text class="t-mid" x="205" y="125">東京は 10</text>
      <path class="line" :class="m.c" :d="n === 0 ? 'M505 68 V 96 m -5 -7 l 5 7 l 5 -7' : 'M290 68 C 320 92 380 84 424 100 m -11 0 l 11 0 l -7 -8'" />
      <rect class="box" :class="m.c" x="430" y="102" width="150" height="46" rx="6" />
      <text class="t-mid" :class="'t-' + m.c" x="505" y="125">大阪は {{ m.osaka }}</text>
      <path class="line dash" d="M284 125 H 426" />
      <rect class="box" :class="m.c" x="20" y="172" width="640" height="40" rx="6" />
      <text class="t-strong" :class="'t-' + m.c" x="36" y="192">A の合計: 10 + {{ m.osaka }} = {{ m.sum }}</text>
      <text class="t-sub t-end" x="644" y="192">2 回目に見たのは: {{ m.src }}</text>
    </svg>
    <p class="fx-note">{{ m.n }}</p>
  </div>
</template>
