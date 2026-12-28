<script setup lang="ts">
// async/03 全体像:samples/async/03/Main.java が標準エラー出力に出す、1 秒ごとの件数(0 〜 31 秒)と expected.txt
import { computed, ref } from 'vue'

const fixed = Array(32).fill(1000)
const double = Array.from({ length: 32 }, (_, i) => ([0, 1, 3, 7, 15, 31].includes(i) ? 1000 : 0))
const jitter = [1000, 1000, 0, 251, 497, 252, 0, 30, 110, 219, 250, 249, 119, 23, 0, 2, 14, 31, 38, 68, 70, 61, 75, 84, 43, 41, 29, 2, 0, 0, 0, 0]
const cases = [
  { b: '1 秒ごと', v: fixed, t: '120 秒たっても、1,000 件すべてが残った', ok: false, n: '相手は 10 秒で直った。それでも、毎秒 1,000 件の再送に押しつぶされ、1 件も処理できない。止めているのは、こちらの再送。' },
  { b: '倍に延ばす', v: double, t: '120 秒たっても、1,000 件すべてが残った', ok: false, n: '送る回数は減った。しかし、同時に失敗した 1,000 件は、次も同時に来る。波の高さは変わらない。' },
  { b: '倍に延ばし、ばらけさせる', v: jitter, t: '28 秒で、全部終わった', ok: true, n: '待つ時間に、乱数を足した。波がならされ、相手が処理できる量に収まる。足したのは、式 1 つ。' }
]
const n = ref(1)
const c = computed(() => cases[n.value])
const x = (i: number) => 60 + i * 19
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>再送のしかた</span>
      <div class="fx-seg" role="radiogroup" aria-label="再送のしかた">
        <button v-for="(k, i) in cases" :key="k.b" role="radio" :aria-checked="n === i" @click="n = i">{{ k.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 206" role="img" aria-label="1 秒ごとに届いた件数の棒グラフ">
      <rect class="box bad" :x="x(0)" y="24" width="190" height="126" style="stroke: none; opacity: .5" />
      <text class="t-sub t-mid" :x="x(5)" y="14">相手が停止(0 〜 10 秒)</text>
      <rect v-for="(v, i) in c.v" :key="i" class="box" :class="v > 300 ? 'bad' : 'accent'" :x="x(i) + 2" :y="150 - v * 0.12" width="15" :height="v * 0.12" />
      <line class="line dash" x1="56" x2="668" :y1="150 - 36" :y2="150 - 36" />
      <text class="t-sub t-end" x="52" y="114">300</text>
      <text class="t-sub t-end" x="52" y="32">1000</text>
      <line class="line" x1="56" x2="668" y1="150" y2="150" />
      <text v-for="s in [0, 10, 20, 30]" :key="s" class="t-sub t-mid" :x="x(s)" y="164">{{ s }} 秒</text>
      <text class="t-strong" :class="c.ok ? 't-good' : 't-bad'" x="60" y="192">{{ c.t }}</text>
    </svg>
    <p class="fx-note">{{ c.n }}(点線は、超えると全部が時間切れになる量)</p>
  </div>
</template>
