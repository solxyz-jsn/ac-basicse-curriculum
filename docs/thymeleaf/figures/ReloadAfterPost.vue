<script setup lang="ts">
// thymeleaf/03:POST の後に画面を返す場合と、移動させる場合の、再読み込みの結果。実際に動かして確かめた([aoba 3 個, aoba 3 個] と [aoba 3 個])
import { computed, ref } from 'vue'

const prg = ref(false)
const rows = computed(() => prg.value
  ? [{ t: 'POST /orders', r: '302 /orders/complete へ', k: '登録 1 件目' }, { t: 'GET /orders/complete', r: '200 完了画面', k: '' }, { t: 'GET /orders/complete', r: '200 完了画面', k: '' }]
  : [{ t: 'POST /orders', r: '200 完了画面', k: '登録 1 件目' }, { t: 'POST /orders', r: '200 完了画面', k: '登録 2 件目' }])
const reload = computed(() => prg.value ? 2 : 1)
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>登録した後の返事</span>
      <div class="fx-seg" role="radiogroup" aria-label="登録した後の返事">
        <button role="radio" :aria-checked="!prg" @click="prg = false">画面を返す</button>
        <button role="radio" :aria-checked="prg" @click="prg = true">移動させる(PRG)</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 186" role="img" aria-label="ブラウザーが送るリクエストの列と、登録された件数">
      <g v-for="(r, i) in rows" :key="prg + '-' + i">
        <text class="t-sub" x="20" :y="26 + i * 46">{{ i === reload ? '再読み込み' : i === 0 ? '登録する' : '自動で移動' }}</text>
        <rect class="box" :class="i === reload && !prg ? 'bad' : r.k ? 'accent' : ''" x="110" :y="8 + i * 46" width="220" height="36" rx="5" />
        <text class="t-mono" x="124" :y="26 + i * 46">{{ r.t }}</text>
        <text x="346" :y="26 + i * 46">{{ r.r }}</text>
        <text class="t-strong t-end" :class="i === reload && !prg ? 't-bad' : 't-accent'" x="660" :y="26 + i * 46">{{ r.k }}</text>
      </g>
      <rect class="box" :class="prg ? 'good' : 'bad'" x="20" y="148" width="640" height="32" rx="6" />
      <text class="t-strong" :class="prg ? 't-good' : 't-bad'" x="36" y="164">{{ prg ? '登録は 1 件のまま' : '同じ受注が 2 件' }}</text>
    </svg>
    <p class="fx-note">{{ prg ? '再読み込みでもう一度送られるのは、最後の GET。何度送っても、登録は起きない。' : '再読み込みでもう一度送られるのは、最後のリクエスト。それが POST なので、登録が繰り返される。' }}</p>
  </div>
</template>
