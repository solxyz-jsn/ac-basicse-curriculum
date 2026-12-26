<script setup lang="ts">
// iac/01 全体像:samples/iac/01 の first.out と drift.out
import { computed, ref } from 'vue'

const cases = [
  { b: 'はじめて', code: ['ap1 8080', 'ap2 8080', 'lb'], real: ['', '', ''], act: ['作る', '作る', '作る'], n: 'コードにあって、実物にない。だから 3 つとも作る。lb は ap の一覧を使うので、ap の後に作られる。' },
  { b: 'もう一度', code: ['ap1 8080', 'ap2 8080', 'lb'], real: ['ap1 8080', 'ap2 8080', 'lb'], act: ['何もしない', '何もしない', '何もしない'], n: '同じものがあるので、何もしない。手順書と違い、何度実行しても結果が同じになる。' },
  { b: '手で書き換えた', code: ['ap1 8080', 'ap2 8080', 'lb'], real: ['ap1 9090', 'ap2 8080', 'lb'], act: ['コードに戻す', '何もしない', '何もしない'], n: '障害対応で 9090 に変えたことを、コードは知らない。次に apply した人が、気づかずに 8080 へ戻してしまう。' }
]
const n = ref(2)
const c = computed(() => cases[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>apply する場面</span>
      <div class="fx-seg" role="radiogroup" aria-label="apply する場面">
        <button v-for="(k, i) in cases" :key="k.b" role="radio" :aria-checked="n === i" @click="n = i">{{ k.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 186" role="img" aria-label="コードと実物を比べて、差だけを実行する様子">
      <text class="t-strong" x="16" y="14">コード(あるべき姿)</text>
      <text class="t-strong" x="266" y="14">差</text>
      <text class="t-strong" x="484" y="14">実物</text>
      <g v-for="(name, i) in c.code" :key="i">
        <rect class="box accent" x="16" :y="32 + i * 50" width="180" height="38" rx="6" />
        <text class="t-mono" x="30" :y="51 + i * 50">{{ name }}</text>
        <path class="line" :d="`M204 ${51 + i * 50} H 256 M 412 ${51 + i * 50} H 474 m -7 -5 l 7 5 l -7 5`" />
        <text class="t-strong" :class="c.act[i] === '何もしない' ? 't-sub' : c.act[i] === '作る' ? 't-good' : 't-bad'" x="266" :y="51 + i * 50">{{ c.act[i] }}</text>
        <rect class="box" :class="c.real[i] === '' ? '' : c.real[i] === name ? 'good' : 'bad'" x="484" :y="32 + i * 50" width="180" height="38" rx="6" :style="c.real[i] ? '' : 'stroke-dasharray: 4 4'" />
        <text :class="c.real[i] ? 't-mono' : 't-sub'" x="498" :y="51 + i * 50">{{ c.real[i] || '(まだない)' }}</text>
      </g>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
