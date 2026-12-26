<script setup lang="ts">
// spa/05 全体像:覚えさせ方と、見えるもの。名前が変わることは samples/spa/05/build.out(名前の文字は説明用)
import { computed, ref } from 'vue'

const cases = [
  { b: '全部を長く覚える', html: '古いまま使う', js: '古い版', ok: false, n: 'index.html が古いので、古い名前しか知らない。新しいファイルがあることに、気づかない。' },
  { b: 'index.html だけ毎回聞く', html: '新しいものが届く', js: '新しい版', ok: true, n: '新しい index.html に、新しい名前が書いてある。変わっていないファイルは、覚えているものを使うので速い。' },
  { b: '何も覚えない', html: '新しいものが届く', js: '新しい版(毎回、全部を取り直す)', ok: true, n: '正しく見えるが、変わっていないファイルまで、毎回取りに行く。遅い回線では、開くたびに待つ。' }
]
const n = ref(0)
const c = computed(() => cases[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>覚えさせ方</span>
      <div class="fx-seg" role="radiogroup" aria-label="覚えさせ方">
        <button v-for="(x, i) in cases" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 184" role="img" aria-label="サーバーにある新しい版と、ブラウザーに見える版">
      <text class="t-strong" x="12" y="14">サーバー(新しい版)</text>
      <rect class="box accent" x="12" y="30" width="270" height="44" rx="6" />
      <text class="t-mono" x="26" y="52">index.html</text>
      <rect class="box accent" x="12" y="88" width="270" height="44" rx="6" />
      <text class="t-mono" x="26" y="110">OrderNew-<tspan class="t-accent t-strong">新しい印</tspan>.js</text>
      <text class="t-strong" x="380" y="14">利用者のブラウザー</text>
      <rect class="box" :class="c.ok ? 'good' : 'bad'" x="380" y="30" width="288" height="44" rx="6" />
      <text x="394" y="52" :class="c.ok ? 't-good' : 't-bad'">{{ c.html }}</text>
      <rect class="box" :class="c.ok ? 'good' : 'bad'" x="380" y="88" width="288" height="44" rx="6" />
      <text class="t-mono" :class="c.ok ? 't-good' : 't-bad'" x="394" y="110">OrderNew-{{ c.ok ? '新しい' : '古い' }}印.js</text>
      <template v-if="c.ok">
        <path class="line good" d="M288 52 H 374 m -8 -6 l 8 6 l -8 6 M 288 110 H 374 m -8 -6 l 8 6 l -8 6" />
      </template>
      <template v-else>
        <path class="line dash" d="M288 52 H 374 M 288 110 H 374" />
        <text class="t-mid t-sub halo" style="font-size: 12px" x="331" y="81">聞かない</text>
      </template>
      <text class="t-end t-strong" :class="c.ok ? 't-good' : 't-bad'" x="668" y="164">見えるのは {{ c.js }}</text>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
