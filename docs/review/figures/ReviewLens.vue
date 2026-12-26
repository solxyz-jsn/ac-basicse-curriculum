<script setup lang="ts">
// review/01 全体像:観点ごとに目に入る行。コードは samples/review/01/Main.java の cancel、番号は design.txt
import { computed, ref } from 'vue'

const code = [
  'static String cancel(String orderNo, String user) {',
  '    Order order = ORDERS.get(orderNo);',
  '    if (order.status == "出荷済") {',
  '        return "E005";',
  '    }',
  '    order.status = "取消";',
  '    for (Line l : order.lines) {',
  '        STOCK.put(l.product(), STOCK.get(…) + l.quantity());',
  '    }',
  '    System.out.println("取消 " + … + order.tel);',
  '    return "OK";',
  '}'
]
const lenses = [
  { b: 'ただ眺める', on: [] as number[], n: '短くて読みやすい。動かしても正しく取り消せる。このまま承認してしまいそうになる。' },
  { b: '仕様', on: [0, 2], n: '引数の user を使っていない。設計書の 2.(権限)がない。3. は「受付以外」なのに、「出荷済」しか見ていない。' },
  { b: '異常な場合', on: [1, 2, 5], n: '受注がなければ order は null。2 回取り消すと、在庫が 2 回戻る。== では、DB から読んだ値と一致しない。' },
  { b: '安全', on: [0, 9], n: 'だれでも取り消せる。電話番号が、ログに残り続ける。' },
  { b: '読みやすさ', on: [2, 5, 6], n: '状態を文字のまま書くと、打ち間違いに気づけない。l は 1 と見分けにくい。' }
]
const n = ref(0)
const l = computed(() => lenses[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>観点</span>
      <div class="fx-seg" role="radiogroup" aria-label="レビューの観点">
        <button v-for="(x, i) in lenses" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 290" role="img" aria-label="受注を取り消すコードで、選んだ観点から目に入る行">
      <rect class="box" x="20" y="6" width="640" height="278" rx="6" />
      <g v-for="(c, i) in code" :key="i">
        <rect v-if="l.on.includes(i)" class="box bad" x="28" :y="12 + i * 22" width="624" height="21" rx="3" />
        <text class="t-mono" :class="l.on.includes(i) ? 't-bad' : ''" x="42" :y="23 + i * 22" style="white-space: pre">{{ c }}</text>
      </g>
    </svg>
    <p class="fx-note">{{ l.n }}</p>
  </div>
</template>
