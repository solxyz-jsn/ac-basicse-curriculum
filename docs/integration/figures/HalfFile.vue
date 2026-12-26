<script setup lang="ts">
// integration/02 全体像:送っている途中で読む。件数は samples/integration/02/partial.out
import { ref } from 'vue'

const opts = ['そのままの名前で送る', '仮の名前で送る']
const n = ref(0)
const notes = [
  '2 件でも、CSV としては正しく読める。エラーは出ない。残りの 2 件が届いたころには、受け取る側はもう終わっている。',
  '受け取る側は、orders.csv だけを探す。途中のものは名前が違うので、見えない。名前が変わったときには、必ず全部ある。'
]
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>送り方</span>
      <div class="fx-seg" role="radiogroup" aria-label="送り方">
        <button v-for="(x, i) in opts" :key="x" role="radio" :aria-checked="n === i" @click="n = i">{{ x }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 214" role="img" aria-label="送る側、相手のフォルダ、受け取る側の動きを、時間の順に並べた図">
      <text class="t-sub" x="20" y="30">送る側</text>
      <text class="t-sub" x="20" y="96">フォルダ</text>
      <text class="t-sub" x="20" y="166">受け取る側</text>
      <rect class="box accent" x="110" y="14" width="420" height="32" rx="4" />
      <text class="t-mid t-accent" x="320" y="30">送っている(4 件)</text>
      <template v-if="n">
        <rect class="box good" x="540" y="14" width="120" height="32" rx="4" />
        <text class="t-mid t-good" x="600" y="30">名前を変える</text>
      </template>
      <rect class="box" :class="n ? 'dash' : 'bad'" x="110" y="66" width="420" height="60" rx="4" />
      <text class="t-mono t-mid" style="font-size: 13px" x="320" y="84">{{ n ? 'orders.csv.tmp' : 'orders.csv' }}</text>
      <text class="t-mid" :class="n ? 't-sub' : 't-bad'" style="font-size: 13px" x="320" y="108">まだ途中</text>
      <rect class="box good" x="540" y="66" width="120" height="60" rx="4" />
      <text class="t-mono t-mid" style="font-size: 13px" x="600" y="84">orders.csv</text>
      <text class="t-mid t-good" style="font-size: 13px" x="600" y="108">4 件</text>
      <path class="line" :class="n ? '' : 'bad'" d="M320 130 V 146 m -5 -7 l 5 7 l 5 -7" />
      <rect class="box" :class="n ? '' : 'bad'" x="220" y="150" width="200" height="32" rx="4" />
      <text class="t-mid" :class="n ? '' : 't-bad'" x="320" y="166">{{ n ? 'まだ届いていない' : '2 件を取り込んだ' }}</text>
      <template v-if="n">
        <path class="line good" d="M600 130 V 146 m -5 -7 l 5 7 l 5 -7" />
        <rect class="box good" x="520" y="150" width="140" height="32" rx="4" />
        <text class="t-mid t-good" x="590" y="166">4 件を取り込んだ</text>
      </template>
      <path class="line" d="M110 202 H 660 m -8 -5 l 8 5 l -8 5" />
      <text class="t-sub" x="20" y="202">時間</text>
    </svg>
    <p class="fx-note">{{ notes[n] }}</p>
  </div>
</template>
