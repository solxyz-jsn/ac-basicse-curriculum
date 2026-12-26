<script setup lang="ts">
// openapi/03 全体像:仕様書から作られるもの。結果は samples/openapi/03/gen.out
import { ref } from 'vue'

const opts = ['はじめ', '検索に必須の条件を足す']
const n = ref(0)
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>仕様書</span>
      <div class="fx-seg" role="radiogroup" aria-label="仕様書">
        <button v-for="(x, i) in opts" :key="x" role="radio" :aria-checked="n === i" @click="n = i">{{ x }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 224" role="img" aria-label="仕様書から、Java の interface、画面の型、文書が作られ、人が書いたクラスが interface につながる">
      <rect class="box" :class="n ? 'accent' : ''" x="12" y="76" width="150" height="60" rx="6" />
      <text class="t-mid t-strong" x="87" y="97">order.yaml</text>
      <text class="t-mid" :class="n ? 't-accent' : 't-sub'" style="font-size: 12px" x="87" y="117">{{ n ? '+ from(必須)' : '人が書く' }}</text>
      <path class="line" d="M166 96 L 234 42 m -10 2 l 10 -2 l -4 9" />
      <path class="line" d="M166 106 H 234 m -8 -6 l 8 6 l -8 6" />
      <path class="line" d="M166 116 L 234 170 m -4 -9 l 4 9 l -10 -2" />
      <g v-for="(r, i) in [['OrderApi.java', 'URL、検査、メソッドの形'], ['画面の型(TypeScript)', '項目と、呼び出しの関数'], ['文書(HTML)', '人が読む']]" :key="r[0]">
        <rect class="box" :class="n ? 'accent' : ''" x="240" :y="10 + i * 64" width="190" height="56" rx="6" />
        <text class="t-mid t-strong" x="335" :y="30 + i * 64">{{ r[0] }}</text>
        <text class="t-mid" :class="n ? 't-accent' : 't-sub'" style="font-size: 12px" x="335" :y="50 + i * 64">{{ n ? '作り直した' : r[1] }}</text>
      </g>
      <rect class="box" :class="n ? 'bad' : 'good'" x="498" y="10" width="170" height="56" rx="6" />
      <text class="t-mid t-strong" x="583" y="30">OrderController</text>
      <text class="t-mid" :class="n ? 't-bad' : 't-good'" style="font-size: 12px" x="583" y="50">人が書く。中身だけ</text>
      <path class="line" :class="n ? 'bad' : 'good'" d="M492 38 H 436 m 8 -6 l -8 6 l 8 6" />
      <text class="t-mid t-strong" :class="n ? 't-bad' : 't-good'" x="583" y="90">{{ n ? 'コンパイルできない' : 'コンパイルできる' }}</text>
      <text v-if="n" class="t-mid t-bad" style="font-size: 12px" x="583" y="112">searchOrders の形が違う</text>
    </svg>
    <p class="fx-note">{{ n === 0 ? '人が書くのは、仕様書と、中身の 2 か所だけ。URL や項目の名前を、書き写す所がない。' : '仕様書しか直していないのに、サーバーの側の直すべき所が、その場で分かる。結合試験まで待たない。' }}</p>
  </div>
</template>
