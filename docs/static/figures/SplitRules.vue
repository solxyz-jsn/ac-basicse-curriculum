<script setup lang="ts">
// static/04 全体像:規約の行き先。分け方は samples/static/04/rules.csv
import { computed, ref } from 'vue'

const cases = [
  { b: '例外を握りつぶさない', to: 0, why: 'ファイルを見れば決まる', n: 'PMD の EmptyCatchBlock が、毎回、全部のファイルを見る。人は、もう探さなくてよい。' },
  { b: 'DB を直接呼ばない', to: 0, why: 'import を見れば決まる', n: '設計の決まりも、形にできれば機械で守れる。図に描いただけの決まりは、半年で崩れる。' },
  { b: '字下げは 4 文字', to: 1, why: '道具が直せる', n: '指摘もしない。保存したときに、もう直っている。' },
  { b: '業務の言葉と合う名前', to: 2, why: '業務を知らないと決まらない', n: 'これに時間を使うために、ほかの 3 つを人から取り上げる。' }
]
const boxes = [
  { t: '機械', d: 'CI で失敗にする' },
  { t: '書式', d: '自動で直す' },
  { t: '人', d: 'レビューで話す' }
]
const n = ref(0)
const c = computed(() => cases[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>規約の行</span>
      <div class="fx-seg" role="radiogroup" aria-label="規約の行">
        <button v-for="(x, i) in cases" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 186" role="img" aria-label="規約の 1 行が、機械、書式、人のどこへ行くか">
      <rect class="box" x="12" y="66" width="210" height="54" rx="6" />
      <text class="t-mid t-strong" x="117" y="93">{{ c.b }}</text>
      <text class="t-mid t-sub" x="117" y="138">{{ c.why }}</text>
      <path class="line accent" :d="`M226 93 H 330 V ${32 + c.to * 61} H 440 m -8 -6 l 8 6 l -8 6`" />
      <g v-for="(b, i) in boxes" :key="b.t">
        <rect class="box" :class="i === c.to ? 'accent' : 'dash'" x="446" :y="8 + i * 61" width="222" height="48" rx="6" />
        <text class="t-strong" :class="i === c.to ? 't-accent' : 't-sub'" x="462" :y="32 + i * 61">{{ b.t }}</text>
        <text class="t-end" :class="i === c.to ? '' : 't-sub'" x="654" :y="32 + i * 61">{{ b.d }}</text>
      </g>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
