<script setup lang="ts">
// iac/02 全体像:samples/iac/02/app.out と、node app.mjs --ids の結果(キュー 1 組は、本体・失敗の置き場・アラーム)
import { computed, ref } from 'vue'

const n = ref(3)
const names = ['orders', 'shipments', 'invoices']
const shown = computed(() => names.slice(0, n.value))
const kinds = ['キュー', '失敗の置き場', 'アラーム']
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>キューの数</span>
      <div class="fx-seg" role="radiogroup" aria-label="コードに書いたキューの数">
        <button v-for="k in 3" :key="k" role="radio" :aria-checked="n === k" @click="n = k">{{ k }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 190" role="img" aria-label="CDK のコード 1 行が、テンプレートの 3 つの部品に広がる様子">
      <text class="t-strong" x="16" y="14">CDK のコード</text>
      <text class="t-strong" x="296" y="14">できるテンプレート(CloudFormation)</text>
      <g v-for="(q, i) in shown" :key="q">
        <rect class="box accent" x="16" :y="30 + i * 46" width="220" height="36" rx="6" />
        <text class="t-mono" x="28" :y="48 + i * 46">SafeQueue('{{ q }}')</text>
        <path class="line" :d="`M242 ${48 + i * 46} H 286 m -7 -5 l 7 5 l -7 5`" />
        <g v-for="(k, j) in kinds" :key="k">
          <rect class="box good" :x="296 + j * 124" :y="30 + i * 46" width="118" height="36" rx="6" />
          <text class="t-mid" :x="355 + j * 124" :y="48 + i * 46">{{ k }}</text>
        </g>
      </g>
      <text class="t-strong t-good" x="296" y="178">部品 {{ n * 3 }} 個</text>
    </svg>
    <p class="fx-note">1 行足すと、会社の決まり(失敗の置き場とアラーム)の付いたキューが 1 組増える。YAML では、この 3 つを毎回書き写すので、アラームだけ忘れることがある。</p>
  </div>
</template>
