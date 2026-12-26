<script setup lang="ts">
// static/03 全体像:差分の行の数は samples/static/03/format.out(14 行と 2 行)
import { computed, ref } from 'vue'

const opts = ['書式も一緒に直した', '先に書式だけをそろえた']
const n = ref(0)
const D = [
  [
    ['-', 'class Fee{'], ['-', '  int calc(int amount,String area)'], ['-', '  {'], ['-', '    int fee=amount>=5000?0:600;'],
    ['-', '      if(area.equals("離島"))'], ['-', '          { fee+=500; }'], ['-', '\treturn fee;'],
    ['+', 'class Fee {'], ['+', '  int calc(int amount, String area) {'], ['+', '    int fee = amount >= 5000 ? 0 : 600;'],
    ['+', '    if (area.equals("離島") || area.equals("沖縄")) {'], ['+', '      fee += 500;'], ['+', '    }'], ['+', '    return fee;']
  ],
  [
    [' ', '    int fee = amount >= 5000 ? 0 : 600;'], ['-', '    if (area.equals("離島")) {'],
    ['+', '    if (area.equals("離島") || area.equals("沖縄")) {'], [' ', '      fee += 500;']
  ]
]
const d = computed(() => D[n.value])
const count = computed(() => d.value.filter((x) => x[0] !== ' ').length)
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>直し方</span>
      <div class="fx-seg" role="radiogroup" aria-label="直し方">
        <button v-for="(x, i) in opts" :key="x" role="radio" :aria-checked="n === i" @click="n = i">{{ x }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 324" role="img" :aria-label="`レビューする人に見える差分。${count} 行`">
      <text class="t-sub" x="12" y="14">レビューする人に見えるもの</text>
      <text class="t-end t-strong" :class="n === 0 ? 't-bad' : 't-good'" x="668" y="14">差分 {{ count }} 行</text>
      <g v-for="(l, i) in d" :key="i">
        <rect v-if="l[0] !== ' '" class="box" :class="l[0] === '-' ? 'bad' : 'good'" x="12" :y="30 + i * 21" width="656" height="19" rx="2" />
        <text class="t-mono" style="font-size: 12px; white-space: pre" x="24" :y="40 + i * 21">{{ l[0] }} {{ l[1].replace('\t', '    ') }}</text>
      </g>
    </svg>
    <p class="fx-note">{{ n === 0 ? '「沖縄」がどこにあるか、探してみてください。税や条件が 1 つ変わっていても、気づけません。' : '何が変わったかが、一目で分かる。書式だけのコミットは、道具が作ったものなので、1 行ずつ見なくてよい。' }}</p>
  </div>
</template>
