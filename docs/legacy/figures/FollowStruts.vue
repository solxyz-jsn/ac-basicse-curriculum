<script setup lang="ts">
// legacy/01 全体像:入力ごとの道。結果は samples/legacy/01/expected.txt
import { computed, ref } from 'vue'

const cases = [
  { b: '数量 10', stop: 3, res: '"success"', to: '/orderList.do へ移す', where: 'forward name="success"', cls: 'good', n: '"success" は画面の名前ではない。どこへ行くかは、設定の forward が決めている。' },
  { b: '数量 十', stop: 1, res: '', to: 'orderInput.jsp へ戻る', where: 'input="…/orderInput.jsp"', cls: 'accent', n: '検査で落ちると、Action は動かない。Action に印を置いて「来ない」と悩むときは、ここを見る。' },
  { b: '数量 500', stop: 3, res: '"stockShort"', to: 'stockShort.jsp を出す', where: 'forward name="stockShort"', cls: 'accent', n: '業務の判断で、別の画面へ。結果の名前を見れば、分かれ道がいくつあるかも分かる。' }
]
const steps = ['設定で path を探す', 'Form に入れて検査', 'Action を動かす']
const n = ref(0)
const c = computed(() => cases[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>入力</span>
      <div class="fx-seg" role="radiogroup" aria-label="入力">
        <button v-for="(x, i) in cases" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 186" role="img" :aria-label="`${c.b} のとき、${c.to}`">
      <text class="t-mono" x="12" y="14">/orderSave.do</text>
      <g v-for="(s, i) in steps" :key="s">
        <rect class="box" :class="i < c.stop ? '' : i === c.stop ? 'accent' : i === 2 && c.stop === 3 ? 'good' : 'dash'" :x="12 + i * 230" y="34" width="196" height="52" rx="6" />
        <text class="t-mid t-strong" :class="i > c.stop ? 't-sub' : ''" :x="110 + i * 230" y="52">{{ s }}</text>
        <text class="t-mid" style="font-size: 12px" :class="i === c.stop ? 't-accent' : 't-sub'" :x="110 + i * 230" y="72">{{ i === 1 && c.stop === 1 ? '数字ではない' : i === 2 ? (c.stop === 3 ? '→ ' + c.res : '動かない') : 'OK' }}</text>
        <path v-if="i < 2" class="line" :class="i < c.stop ? '' : 'dash'" :d="`M${212 + i * 230} 60 h 24 m -8 -6 l 8 6 l -8 6`" />
      </g>
      <path class="line" :class="c.cls" :d="c.stop === 1 ? 'M340 90 V 124 m -6 -8 l 6 8 l 6 -8' : 'M570 90 V 124 m -6 -8 l 6 8 l 6 -8'" />
      <rect class="box" :class="c.cls" x="12" y="130" width="656" height="46" rx="6" />
      <text class="t-strong" :class="'t-' + c.cls" x="28" y="153">{{ c.to }}</text>
      <text class="t-end t-mono t-sub" x="652" y="153">{{ c.where }}</text>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
