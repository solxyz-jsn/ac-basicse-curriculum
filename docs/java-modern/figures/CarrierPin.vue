<script setup lang="ts">
// java-modern/06:待ち始めた仮想スレッドは OS のスレッドから降りる。JDK 21〜23 では、synchronized の中で待つと降りられない
// 結果は samples/java-modern/06/Pinned.java を OS のスレッド 2 本で動かした出力(最大 20 件 / 最大 2 件)
import { ref } from 'vue'

const pinned = ref(false)
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>返事を待つ場所</span>
      <div class="fx-seg" role="radiogroup" aria-label="返事を待つ場所">
        <button role="radio" :aria-checked="!pinned" @click="pinned = false">ふつうの場所</button>
        <button role="radio" :aria-checked="pinned" @click="pinned = true">synchronized の中(JDK 21)</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 214" role="img" aria-label="2 本の OS スレッドの上に、待っている仮想スレッドが残るかどうか">
      <text class="t-sub" x="20" y="14">返事を待っている仮想スレッド</text>
      <rect class="box" x="20" y="26" width="640" height="46" rx="8" />
      <template v-if="!pinned">
        <g v-for="i in 2" :key="i">
          <rect class="box good" :x="40 + (i - 1) * 110" y="33" width="90" height="32" rx="6" />
          <text class="t-mono t-mid" :x="85 + (i - 1) * 110" y="49">仮想 {{ i }}</text>
        </g>
        <text class="t-sub" x="270" y="49">OS のスレッドを使わずに待つ</text>
      </template>
      <text v-else class="t-sub" x="40" y="49">(いない。降りられない)</text>
      <g v-for="i in 2" :key="'c' + i">
        <rect class="box" :class="pinned ? 'bad' : 'accent'" :x="20 + (i - 1) * 220" y="94" width="200" height="38" rx="6" />
        <text class="t-strong t-mid" :class="pinned ? 't-bad' : ''" :x="120 + (i - 1) * 220" y="113">{{ pinned ? `仮想 ${i} が待っている` : `仮想 ${i + 2} が動く` }}</text>
        <rect class="box" :x="20 + (i - 1) * 220" y="136" width="200" height="30" rx="4" />
        <text class="t-sub t-mid" :x="120 + (i - 1) * 220" y="151">OS のスレッド {{ i }}</text>
      </g>
      <text class="t-sub" x="460" y="106">順番待ち</text>
      <text class="t-mono" :class="pinned ? 't-bad' : ''" x="460" y="128">{{ pinned ? '仮想 3, 4, 5, …' : '仮想 5, 6, 7, …' }}</text>
      <text class="t-sub" x="460" y="151">{{ pinned ? '動けない' : 'すぐに番が来る' }}</text>
      <text class="t-strong" :class="pinned ? 't-bad' : 't-good'" x="20" y="194">20 件を動かすと、同時に最大 {{ pinned ? 2 : 20 }} 件</text>
    </svg>
    <p class="fx-note">{{ pinned ? 'OS のスレッドの数が、そのまま同時に待てる数の上限になる。仮想スレッドにした意味がない。JDK 24 で、この制約はほぼなくなった。' : '待ち始めると OS のスレッドから降り、空いた場所で次の仮想スレッドが動く。返事が来たら、空いている OS のスレッドで続きを動かす。' }}</p>
  </div>
</template>
