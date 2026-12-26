<script setup lang="ts">
// cicd/04 全体像:current の付け替え。流れは samples/cicd/04/release.out の 1.2.0
import { computed, ref } from 'vue'

const cases = [
  { b: '1 置く', cur: 1, run: '1.1.0', see: '1.1.0 の画面', ok: true, n: '1.2.0 を隣に置いた。利用者は、まだ 1.1.0 を使っている。ここで失敗しても、だれも困らない。' },
  { b: '2 切り替える', cur: 2, run: '1.2.0', see: '確かめている途中', ok: false, n: '印を付け替えて、再起動した。プロセスは動いている。でも、まだ「成功」とは言わない。' },
  { b: '3 確かめる', cur: 2, run: '1.2.0', see: '503 DB につながらない', ok: false, n: '/health に聞くと、503 が返った。プロセスがあるかを見るだけなら、ここで「成功」にしていた。' },
  { b: '4 戻す', cur: 1, run: '1.1.0', see: '1.1.0 の画面', ok: true, n: '印を戻して、再起動した。1.2.0 のフォルダは残っているので、後で原因を調べられる。' }
]
const vers = ['1.0.0', '1.1.0', '1.2.0']
const n = ref(0)
const c = computed(() => cases[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>手順</span>
      <div class="fx-seg" role="radiogroup" aria-label="手順">
        <button v-for="(x, i) in cases" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 186" role="img" aria-label="releases の下の 3 つの版と、current の指す先">
      <text class="t-sub" x="250" y="14">releases/</text>
      <g v-for="(v, i) in vers" :key="v">
        <rect class="box" :class="i === c.cur ? (c.ok ? 'good' : 'bad') : ''" x="250" :y="28 + i * 50" width="160" height="38" rx="6" />
        <text class="t-mono" :class="i === c.cur ? (c.ok ? 't-good' : 't-bad') : ''" x="266" :y="47 + i * 50">{{ v }}</text>
        <text v-if="i === 2" class="t-end t-sub" style="font-size: 12px" x="398" :y="47 + i * 50">不具合あり</text>
      </g>
      <rect class="box accent" x="12" y="78" width="130" height="38" rx="6" />
      <text class="t-mono t-mid" x="77" y="97">current</text>
      <path class="line accent" :d="c.cur === 1 ? 'M146 97 H 244 m -8 -6 l 8 6 l -8 6' : 'M146 97 H 190 V 147 H 244 m -8 -6 l 8 6 l -8 6'" />
      <text class="t-sub" x="450" y="38">動いている版</text>
      <text class="t-strong" x="450" y="62">{{ c.run }}</text>
      <text class="t-sub" x="450" y="102">/ の画面と /health</text>
      <rect class="box" :class="c.ok ? 'good' : n === 2 ? 'bad' : 'dash'" x="450" y="118" width="216" height="38" rx="6" />
      <text class="t-mid" :class="c.ok ? 't-good' : n === 2 ? 't-bad' : 't-sub'" x="558" y="137">{{ c.see }}</text>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
