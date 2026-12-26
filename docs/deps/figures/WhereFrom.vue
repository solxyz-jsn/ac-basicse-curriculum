<script setup lang="ts">
// deps/01 全体像:SBOM の部品と、来た道。値は samples/deps/01/run.out
import { computed, ref } from 'vue'

const cases = [
  { b: 'postgresql', on: ['pg'], ans: 'はい。自分で書いた', cls: 'good', n: '直接の依存。pom.xml を見れば分かる。' },
  { b: 'jackson-core', on: ['jd', 'jc'], ans: 'はい。jackson-databind が連れてきた', cls: 'accent', n: 'pom.xml には、名前がない。書いていないので「使っていません」と答えると、間違いになる。' },
  { b: 'checker-qual', on: ['pg', 'cq'], ans: 'はい。postgresql が連れてきた', cls: 'accent', n: '名前を見たこともない部品が、動くものの中に入っている。' },
  { b: 'log4j', on: [], ans: 'いいえ。5 つの中にない', cls: 'good', n: '全部を並べてあるので、「ない」と言い切れる。一覧がなければ、調べるのに何日もかかる。' }
]
const boxes = [
  { id: 'jd', t: 'jackson-databind', x: 200, y: 24, d: true },
  { id: 'pg', t: 'postgresql', x: 200, y: 124, d: true },
  { id: 'jc', t: 'jackson-core', x: 460, y: 8, d: false },
  { id: 'ja', t: 'jackson-annotations', x: 460, y: 58, d: false },
  { id: 'cq', t: 'checker-qual', x: 460, y: 124, d: false }
]
const n = ref(1)
const c = computed(() => cases[n.value])
const on = (id: string) => c.value.on.includes(id)
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>探す名前</span>
      <div class="fx-seg" role="radiogroup" aria-label="探す名前">
        <button v-for="(x, i) in cases" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 226" role="img" aria-label="自分のアプリ、書いた 2 つの部品、連れてこられた 3 つの部品">
      <rect class="box" x="12" y="72" width="120" height="44" rx="6" />
      <text class="t-mid t-strong" x="72" y="94">自分のアプリ</text>
      <path class="line" :class="on('jd') ? 'accent' : ''" d="M136 88 L 194 48" />
      <path class="line" :class="on('pg') ? 'accent' : ''" d="M136 100 L 194 140" />
      <path class="line" :class="on('jc') ? 'accent' : 'dash'" d="M384 40 L 454 28" />
      <path class="line dash" d="M384 50 L 454 74" />
      <path class="line" :class="on('cq') ? 'accent' : 'dash'" d="M384 144 L 454 144" />
      <g v-for="b in boxes" :key="b.id">
        <rect class="box" :class="on(b.id) ? 'accent' : b.d ? '' : 'dash'" :x="b.x" :y="b.y" :width="b.d ? 180 : 208" height="40" rx="6" />
        <text class="t-mid t-mono" :class="on(b.id) ? 't-accent' : ''" :x="b.x + (b.d ? 90 : 104)" :y="b.y + 20">{{ b.t }}</text>
      </g>
      <text class="t-mid t-sub" style="font-size: 12px" x="290" y="84">pom.xml に書いた 2 つ</text>
      <text class="t-mid t-sub" style="font-size: 12px" x="564" y="110">連れてこられた 3 つ</text>
      <rect class="box" :class="c.cls" x="12" y="182" width="656" height="36" rx="6" />
      <text class="t-sub" x="28" y="200">「使っていますか」</text>
      <text class="t-strong" :class="'t-' + c.cls" x="176" y="200">{{ c.ans }}</text>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
