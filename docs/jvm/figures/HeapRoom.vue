<script setup lang="ts">
// jvm/01:持ち続ける量と GC の回数。samples/jvm/01/Churn.java を -Xmx256m -XX:+UseG1GC -Dkeep=N で5 回ずつ動かした実測(2026年12月、JDK 25、CPU 4)
import { computed, ref } from 'vue'

const cases = [
  { keep: 20, gc: '14', c: 'good', n: '持ち続ける量が少ないので、空きが広い。GC はたまにしか起きない。' },
  { keep: 200, gc: '61〜66', c: 'accent', n: '空きが狭くなり、すぐにいっぱいになる。同じ仕事をしているのに、GC の回数が 4 倍を超える。' },
  { keep: 240, gc: '341〜520', c: 'bad', n: 'ほとんど空きがない。落ちてはいないが、GC ばかりしている。画面が急に遅くなるのは、この段階。' },
  { keep: 260, gc: '', c: 'bad', n: 'ヒープの上限を超え、OutOfMemoryError になった。' }
]
const n = ref(0)
const c = computed(() => cases[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>持ち続けるデータ</span>
      <div class="fx-seg" role="radiogroup" aria-label="持ち続けるデータの量">
        <button v-for="(x, i) in cases" :key="x.keep" role="radio" :aria-checked="n === i" @click="n = i">{{ x.keep }} MB</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 118" role="img" aria-label="ヒープ 256 MB のうち、持ち続けているデータと空きの割合と、GC の回数">
      <rect class="box" x="16" y="24" width="640" height="40" rx="6" />
      <rect class="box" :class="c.c" x="16" y="24" :width="Math.min(c.keep, 256) * 2.5" height="40" rx="6" />
      <text class="t-sub t-end" x="656" y="12">ヒープの上限 256 MB</text>
      <text class="t-strong halo" :x="c.keep < 60 ? 76 : 28" y="44">{{ c.keep }} MB</text>
      <text class="t-strong" :class="'t-' + c.c" x="16" y="94">{{ c.gc ? `約 2 GB を処理する間の、若い領域の GC: ${c.gc} 回` : 'java.lang.OutOfMemoryError: Java heap space' }}</text>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
