<script setup lang="ts">
// ai-harness/01 全体像。samples/ai-harness/01 の 2 つの指示ファイルの行と、lint.out の結果
import { computed, ref } from 'vue'

const lines = [
  { b: '品質を十分に意識して', act: 'そのたびに、違うことをする', chk: '確かめられない', c: 'bad', fix: '消す', n: '守ったかどうかを、だれも判定できない。書いても、書かなくても、結果が変わらない行。' },
  { b: './run-tests.sh で動かす', act: '見つからず、自分で別の方法を探す', chk: 'ファイルがない', c: 'bad', fix: '直す(点検で見つける)', n: '半年前は正しかった。古い指示は、指示がないより悪い。もっともらしい間違いのもとになる。' },
  { b: '端数は切り捨て。Money.java を使う', act: '決まった部品を使う', chk: 'テストで分かる', c: 'good', fix: '残す', n: 'コードを読むだけでは分からない、業務の決まり。間違えればテストが落ちるので、守れたかも分かる。' },
  { b: '適用済みの SQL は変えない', act: 'たいてい守る。ときどき忘れる', chk: 'CI で止められる', c: 'accent', fix: '残して、検査も作る', n: '1 回でも破られると困る決まり。お願いだけに頼らず、次のレッスンの検査で必ず止める。' }
]
const n = ref(0)
const c = computed(() => lines[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>指示の 1 行</span>
      <div class="fx-seg" role="radiogroup" aria-label="指示の 1 行">
        <button v-for="(k, i) in ['品質', 'コマンド', '端数', 'SQL']" :key="k" role="radio" :aria-checked="n === i" @click="n = i">{{ k }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 166" role="img" aria-label="指示の 1 行が、エージェントの動きと、確かめ方にどうつながるか">
      <text class="t-sub" x="16" y="16">指示ファイルの行</text>
      <rect class="box" x="16" y="28" width="648" height="34" rx="6" /><text class="t-strong" x="30" y="45">{{ c.b }}</text>
      <path class="line" d="M170 66 V 86 m -5 -7 l 5 7 l 5 -7" />
      <path class="line" d="M510 66 V 86 m -5 -7 l 5 7 l 5 -7" />
      <rect class="box" x="16" y="92" width="318" height="50" rx="6" />
      <text class="t-sub" x="30" y="108">エージェントの動き</text><text x="30" y="128">{{ c.act }}</text>
      <rect class="box" :class="c.c" x="346" y="92" width="318" height="50" rx="6" />
      <text class="t-sub" x="360" y="108">守れたかどうか</text><text x="360" y="128">{{ c.chk }}</text>
      <text class="t-strong" :class="'t-' + c.c" x="16" y="158">この行は: {{ c.fix }}</text>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
