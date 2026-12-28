<script setup lang="ts">
// 環境の準備 図 1:Windows のどこに何が入るか。教材の置き場所と、Docker が動く場所
import { computed, ref } from 'vue'
const ways = [
  { b: 'WSL に Docker を入れる', at: 'Ubuntu の中', n: 'この教材のおすすめ。Docker Engine を Ubuntu の部品として入れる。Docker Desktop は使わない。' },
  { b: 'Docker Desktop を使う', at: 'Docker Desktop 用の場所', n: 'Docker Desktop も、WSL 2 の上で動く。会社の規模によっては有償の契約が要る。教材と JDK は、こちらでも Ubuntu の中に置く。' }
]
const n = ref(0)
const desktop = computed(() => n.value === 1)
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>Docker の入れ方</span>
      <div class="fx-seg" role="radiogroup" aria-label="Docker の入れ方">
        <button v-for="(w, i) in ways" :key="w.b" role="radio" :aria-checked="n === i" @click="n = i">{{ w.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 300" role="img" :aria-label="`Windows の上に WSL 2 があり、その中の Ubuntu に教材と JDK がある。Docker は${ways[n].at}で動く`">
      <rect class="box" x="6" y="6" width="668" height="288" rx="8" />
      <text class="t-strong" x="20" y="24">Windows</text>
      <rect class="box accent" x="20" y="42" width="150" height="44" rx="6" />
      <text class="t-mid" x="95" y="64">エディター(IDE)</text>
      <rect class="box accent" x="190" y="42" width="150" height="44" rx="6" />
      <text class="t-mid" x="265" y="64">ブラウザー</text>
      <text class="t-sub" x="356" y="56">画面を見る、コードを書く</text>
      <text class="t-sub" x="356" y="76">localhost で WSL の中のアプリが見える</text>
      <path class="line accent" d="M95 86 V 106 m -6 -8 l 6 8 l 6 -8" />
      <path class="line accent" d="M265 86 V 106 m -6 -8 l 6 8 l 6 -8" />
      <rect class="box" x="20" y="108" width="640" height="174" rx="8" />
      <text class="t-strong halo" x="110" y="126">WSL 2(Windows の中で Linux を動かす仕組み)</text>
      <rect class="box good" x="34" y="142" :width="desktop ? 380 : 612" height="126" rx="6" />
      <rect class="box" x="46" y="160" width="106" height="40" rx="4" /><text class="t-mid" x="99" y="180">教材のファイル</text>
      <rect class="box" x="164" y="160" width="236" height="40" rx="4" /><text class="t-mid" x="282" y="180">アプリ(JDK、Maven、Node.js)</text>
      <text class="t-strong t-good" x="46" y="222">Ubuntu</text>
      <text class="t-sub" x="46" y="246">コマンドは、全部ここで打つ</text>
      <g v-if="!desktop">
        <rect class="box accent" x="424" y="160" width="208" height="92" rx="6" />
        <text class="t-strong t-mid" x="528" y="182">Docker Engine</text>
        <text class="t-sub t-mid" x="528" y="208">DB などのコンテナ</text>
        <text class="t-sub t-mid" x="528" y="230">Ubuntu の部品として動く</text>
      </g>
      <g v-else>
        <rect class="box accent" x="434" y="142" width="212" height="126" rx="6" />
        <text class="t-strong t-mid" x="540" y="172">Docker Desktop</text>
        <text class="t-sub t-mid" x="540" y="200">DB などのコンテナ</text>
        <text class="t-sub t-mid" x="540" y="222">Ubuntu から docker で呼べる</text>
        <text class="t-sub t-mid" x="540" y="244">契約の確認が要る</text>
      </g>
    </svg>
    <p class="fx-note">{{ ways[n].n }}</p>
  </div>
</template>
