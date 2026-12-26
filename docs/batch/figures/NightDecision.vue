<script setup lang="ts">
// batch/05 全体像:夜中の判断。samples/batch/05/runbook.txt と同じ分け方
import { computed, ref } from 'vue'

const cases = [
  { b: '飛ばした行がある', code: '4', log: '飛ばした: 6 行目 A005 …', act: '続ける。朝、一覧を営業事務に渡す', c: 'good', n: '夜中に直す必要はない。ただし、朝に片付ける人が決まっていることが条件。' },
  { b: '金額が 0', code: '8', log: '6 行目 A005 金額が 0 以下', act: 'その行だけを直し、同じ引数で動かす', c: 'accent', n: '行を増やしたり減らしたりしない。続きの場所が、ずれる。' },
  { b: '電源が落ちた', code: '8', log: '動いていることになっている', act: '本当に止まっているか確かめ、記録を直し、動かす', c: 'accent', n: '落ちた回は、ログに何も残らない。動かし直したときに、この文が出て分かる。' },
  { b: '見たことがない', code: '8', log: '(手順書にない文)', act: '自分で動かし直さない。開発の当番に電話する', c: 'bad', n: '分からないまま動かすと、直せる失敗が、直せない失敗になる。電話してよいことを、手順書に書いておく。' }
]
const n = ref(1)
const c = computed(() => cases[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>起きたこと</span>
      <div class="fx-seg" role="radiogroup" aria-label="起きたこと">
        <button v-for="(x, i) in cases" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 182" role="img" aria-label="終了コードとログから、することを決める流れ">
      <text class="t-sub" x="20" y="12">1 終了コードは?</text>
      <g v-for="(k, i) in ['4', '8']" :key="k">
        <rect class="box" :class="c.code === k ? c.c : ''" :x="20 + i * 84" y="26" width="76" height="46" rx="6" :opacity="c.code === k ? 1 : 0.4" />
        <text class="t-strong t-mid" :class="c.code === k ? 't-' + c.c : ''" :opacity="c.code === k ? 1 : 0.4" :x="58 + i * 84" y="49">{{ k }}</text>
      </g>
      <path class="line" d="M188 49 H 226 m -8 -6 l 8 6 l -8 6" />
      <text class="t-sub" x="236" y="12">2 ログの最後の文は?</text>
      <rect class="box" x="236" y="26" width="424" height="46" rx="6" />
      <text class="t-mono" style="font-size: 13px" x="252" y="49">{{ c.log }}</text>
      <path class="line" d="M340 78 V 104 m -6 -8 l 6 8 l 6 -8" />
      <text class="t-sub" x="20" y="98">すること</text>
      <rect class="box" :class="c.c" x="20" y="112" width="640" height="46" rx="6" />
      <text class="t-strong" :class="'t-' + c.c" x="36" y="135">{{ c.act }}</text>
      <text class="t-sub" x="20" y="174">判断の期限: 2:00。過ぎたら、直っていなくても、業務責任者に電話する</text>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
