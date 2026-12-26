<script setup lang="ts">
// js/03 全体像:昔ながらの script は、すべてのファイルが 1 つの名前の置き場を共有する
// 結果は samples/js/03/check.out(12000 が「12,000 円」にならず「12000」のまま出る)
import { ref } from 'vue'

const mod = ref(false)
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>読み込み方</span>
      <div class="fx-seg" role="radiogroup" aria-label="読み込み方">
        <button role="radio" :aria-checked="!mod" @click="mod = false">昔ながらの script</button>
        <button role="radio" :aria-checked="mod" @click="mod = true">ES モジュール</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 218" role="img" aria-label="2 つのファイルが同じ名前の関数を持つとき、どちらが使われるか">
      <g v-for="(f, i) in [{ n: 'money.js', t: '金額を「12,000 円」にする' }, { n: 'date.js', t: '日付の - を / にする' }]" :key="f.n">
        <text class="t-mono" :x="20 + i * 330" y="12">{{ mod ? '' : 'classic-' }}{{ f.n }}</text>
        <rect class="box" :class="mod ? 'good' : ''" :x="20 + i * 330" y="24" width="310" height="52" rx="6" />
        <text class="t-mono" :x="34 + i * 330" y="41">{{ mod ? 'export ' : '' }}function format</text>
        <text class="t-sub" :x="34 + i * 330" y="61">{{ f.t }}</text>
      </g>
      <template v-if="!mod">
        <path class="line dash" d="M175 80 V 106 m -5 -7 l 5 7 l 5 -7" />
        <path class="line bad" d="M505 80 V 106 m -5 -7 l 5 7 l 5 -7" />
        <rect class="box" x="20" y="112" width="640" height="46" rx="6" />
        <text class="t-sub" x="34" y="127">全ファイル共通の名前の置き場</text>
        <text class="t-mono t-bad" x="34" y="146">format = 日付のほう(後から読んだもので上書き)</text>
      </template>
      <template v-else>
        <path class="line good" d="M175 80 V 106 m -5 -7 l 5 7 l 5 -7" />
        <rect class="box" x="20" y="112" width="640" height="46" rx="6" />
        <text class="t-sub" x="34" y="127">main.js の中だけ</text>
        <text class="t-mono t-good" x="34" y="146">import { format } from './money.js'</text>
      </template>
      <rect class="box" :class="mod ? 'good' : 'bad'" x="20" y="172" width="640" height="36" rx="6" />
      <text class="t-strong" :class="mod ? 't-good' : 't-bad'" x="34" y="190">format(12000) → {{ mod ? '12,000 円' : '12000' }}</text>
    </svg>
    <p class="fx-note">{{ mod ? 'どのファイルの format を使うかを、import で書く。書いていない名前は、外から見えない。' : 'どちらのファイルも、単体では正しい。2 つを同じ画面で読み込んだときだけ壊れ、エラーも出ない。' }}</p>
  </div>
</template>
