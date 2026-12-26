<script setup lang="ts">
// git/04 全体像:同じ 1 行の修正でも、字下げの変更と混ぜるとレビュアーが読む量が変わる
// 行数は samples/git/04 の mixed.sh(git diff --stat)の出力
import { computed, ref } from 'vue'

type C = 'mixed' | 'split'
const c = ref<C>('mixed')
// 22 行のうち 15 行が変更として表示される。メソッドの最後の } は、元のファイルの if の } と同じ字下げになり、差分に出ない
const changed = computed(() => c.value === 'mixed' ? 15 : 1)
const lines = [
  'public class ShippingFee {', '  static int of(int total) {', '    if (total > 5000) {', '      return 0;', '    }', '    return 500;', '  }'
]
const fixed = 2
const indent = (i: number) => i > 0 && i < 6
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>PR の中身</span>
      <div class="fx-seg" role="radiogroup" aria-label="PR の中身">
        <button role="radio" :aria-checked="c === 'mixed'" @click="c = 'mixed'">修正+字下げの変更</button>
        <button role="radio" :aria-checked="c === 'split'" @click="c = 'split'">修正だけ</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 226" role="img" aria-label="レビュアーに表示される差分。混ぜた場合は字下げの変わった行もすべて変更として表示される">
      <text class="t-sub" x="20" y="14">レビュアーに見える差分(ShippingFee.java の先頭)</text>
      <g v-for="(l, i) in lines" :key="i">
        <rect class="box" :class="i === fixed ? 'good' : c === 'mixed' && indent(i) ? 'bad' : ''" x="20" :y="26 + i * 27" width="400" height="23" rx="3" />
        <text class="t-mono code" x="32" :y="38 + i * 27">{{ (c === 'mixed' ? l.replace(/^( +)/, '$1$1') : l).replace('> 5000', i === fixed ? '>= 5000' : '> 5000') }}</text>
        <text v-if="i === fixed" class="t-sub t-good t-end" x="410" :y="38 + i * 27">本当の修正</text>
        <text v-else-if="c === 'mixed' && indent(i)" class="t-sub t-bad t-end" x="410" :y="38 + i * 27">字下げだけ</text>
      </g>
      <text class="t-sub" x="450" y="40">変更として表示される行</text>
      <text class="big" :class="c === 'mixed' ? 't-bad' : 't-good'" x="450" y="76">{{ changed }} 行</text>
      <text class="t-sub" x="450" y="120">そのうち動きが変わる行</text>
      <text class="big t-good" x="450" y="156">1 行</text>
    </svg>
    <p class="fx-note">
      <template v-if="c === 'mixed'">どの行が本当の修正かを、レビュアーが 15 行の中から探すことになる。ほかに動きの変わる行がないことも、全部読まないと言い切れない。</template>
      <template v-else>1 行を見れば、境界値の修正だと分かる。字下げをそろえたいなら、別の PR にする。</template>
    </p>
  </div>
</template>

<style scoped>
.code { white-space: pre }
.big { font-size: 28px; font-weight: 600 }
</style>
