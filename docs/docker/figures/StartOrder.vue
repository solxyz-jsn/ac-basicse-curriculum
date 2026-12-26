<script setup lang="ts">
// docker/02 全体像:DB の準備とアプリの開始。結果は samples/docker/02/up.out(時間の長さは、順番を示すための絵で、測った値ではない)
import { ref } from 'vue'

const opts = ['箱が始まるまで', '使えるまで']
const n = ref(0)
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>アプリが待つもの</span>
      <div class="fx-seg" role="radiogroup" aria-label="アプリが待つもの">
        <button v-for="(x, i) in opts" :key="x" role="radio" :aria-checked="n === i" @click="n = i">{{ x }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 190" role="img" aria-label="DB の箱の準備の流れと、アプリが始まる時点">
      <text class="t-strong" x="12" y="38">db</text>
      <rect class="box dash" x="70" y="20" width="250" height="36" rx="4" />
      <text class="t-mid t-sub" x="195" y="38">中の DB を準備している</text>
      <rect class="box good" x="320" y="20" width="348" height="36" rx="4" />
      <text class="t-mid t-good" x="494" y="38">使える</text>
      <text class="t-strong" x="12" y="104">app</text>
      <template v-if="n === 0">
        <rect class="box bad" x="100" y="86" width="150" height="36" rx="4" />
        <text class="t-mid t-bad" x="175" y="104">つなぎに行く</text>
        <path class="line bad" d="M175 82 V 60 m -6 8 l 6 -8 l 6 8" />
        <text class="t-strong t-bad" x="270" y="104">つながらず、終わった(終了コード 1)</text>
      </template>
      <template v-else>
        <path class="line dash" d="M70 104 H 344" />
        <text class="t-mid t-sub halo" x="207" y="104">待っている</text>
        <rect class="box good" x="350" y="86" width="318" height="36" rx="4" />
        <text class="t-mid t-good" x="509" y="104">つながった。商品 3 件</text>
        <path class="line good" d="M380 82 V 60 m -6 8 l 6 -8 l 6 8" />
      </template>
      <path class="line" d="M70 146 H 668 m -8 -6 l 8 6 l -8 6" />
      <text class="t-sub" style="font-size: 12px" x="70" y="166">docker compose up</text>
      <text class="t-sub t-end" style="font-size: 12px" x="668" y="166">時間</text>
    </svg>
    <p class="fx-note">{{ n === 0 ? 'depends_on: [db] だけの場合。2 回目の up では DB がもう使えるので動く。だから「たまに落ちる」と言われる。' : 'healthcheck が「使える」と答えてから始める。PC の速さが違っても、結果は同じになる。' }}</p>
  </div>
</template>
