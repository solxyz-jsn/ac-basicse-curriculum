<script setup lang="ts">
// concurrency/03 全体像:接続 10 本、要求 100 件。件数は samples/concurrency/03/expected.txt
import { ref } from 'vue'

const release = ref(false)
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>外部 API を待つ間、DB の接続を</span>
      <div class="fx-seg" role="radiogroup" aria-label="接続の持ち方">
        <button role="radio" :aria-checked="!release" @click="release = false">持ったまま</button>
        <button role="radio" :aria-checked="release" @click="release = true">先に返す</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 236" role="img" aria-label="接続 1 本が、0.7 秒の間に何件の要求に使われるか">
      <text class="t-strong" x="16" y="20">10 本ある接続のうち、1 本の使われ方</text>
      <template v-if="!release">
        <g v-for="i in 4" :key="i">
          <rect class="box good" :x="16 + (i - 1) * 140" y="38" width="5" height="40" />
          <rect class="box bad" :x="21 + (i - 1) * 140" y="38" width="133" height="40" />
          <text v-if="i < 4" class="t-sub t-mid" :x="88 + (i - 1) * 140" y="58">API を待つ 0.195 秒</text>
        </g>
      </template>
      <template v-else>
        <rect v-for="i in 10" :key="i" class="box good" :x="16 + (i - 1) * 5" y="38" width="5" height="40" />
        <text class="t-sub" x="80" y="58">1 件 0.005 秒ずつ。あとは空いている</text>
      </template>
      <line class="line" x1="16" x2="660" y1="92" y2="92" />
      <text class="t-sub" x="16" y="106">0 秒</text>
      <line class="line accent" x1="506" x2="506" y1="30" y2="98" />
      <text class="t-sub t-mid t-accent" x="506" y="108">0.7 秒(接続を待てる限界)</text>
      <text class="t-strong" x="16" y="140">100 件の要求の行方</text>
      <g v-for="i in 100" :key="'r' + i">
        <rect class="box" :class="release || i <= 40 ? 'good' : 'bad'" :x="16 + ((i - 1) % 50) * 13" :y="156 + Math.floor((i - 1) / 50) * 18" width="10" height="14" rx="2" />
      </g>
      <text class="t-strong" :class="release ? 't-good' : 't-bad'" x="16" y="214">{{ release ? '成功 100 件' : '成功 40 件、接続を待ちきれずに失敗 60 件' }}</text>
    </svg>
    <p class="fx-note">{{ release ? 'DB を使うのは 0.005 秒だけ。接続がすぐ次に回るので、10 本でも 100 件をさばける。' : '1 本の接続が 0.7 秒の間に回るのは 4 件まで。10 本で 40 件。DB は暇なのに、接続が足りない。' }}</p>
  </div>
</template>
