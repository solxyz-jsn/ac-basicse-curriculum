<script setup lang="ts">
// docker/01 全体像:箱の中身。結果は samples/docker/01/build.out、大きさは SHOW=1 で測った値(2026 年 12 月、arm64)
import { computed, ref } from 'vue'

const opts = ['1 段で作る', '2 段に分ける']
const n = ref(0)
const items = [
  { t: 'コンパイラー(JDK)', need: false },
  { t: 'ソース(App.java)', need: false },
  { t: '手元の .env(パスワード)', need: false },
  { t: 'Java を動かすもの(JRE)', need: true },
  { t: 'できたクラスと部品', need: true }
]
const inBox = (need: boolean) => need || n.value === 0
const count = computed(() => items.filter((i) => inBox(i.need)).length)
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>作り方</span>
      <div class="fx-seg" role="radiogroup" aria-label="作り方">
        <button v-for="(x, i) in opts" :key="x" role="radio" :aria-checked="n === i" @click="n = i">{{ x }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 250" role="img" :aria-label="`渡す箱に入っているもの ${count} 種類`">
      <template v-if="n === 1">
        <rect class="box dash" x="12" y="26" width="270" height="212" rx="8" />
        <text class="t-sub" x="28" y="44">1 段目: 作る箱(渡さない)</text>
        <g v-for="(t, i) in ['コンパイラー(JDK)', 'ソース(App.java)', 'できたクラスと部品']" :key="t">
          <rect class="box" :class="i === 2 ? 'good' : ''" x="28" :y="60 + i * 58" width="238" height="36" rx="4" />
          <text :class="i === 2 ? 't-good' : ''" x="42" :y="78 + i * 58">{{ t }}</text>
        </g>
        <path class="line good" d="M272 194 H 336 m -8 -6 l 8 6 l -8 6" />
        <text class="t-mid t-good halo" style="font-size: 12px" x="308" y="178">これだけ</text>
      </template>
      <rect class="box" x="340" y="26" width="328" height="212" rx="8" />
      <text class="t-strong" x="356" y="44">渡す箱</text>
      <text class="t-end t-strong" :class="n === 0 ? 't-bad' : 't-good'" x="652" y="44">{{ n === 0 ? '186 MB、root で動く' : '77 MB、専用の利用者' }}</text>
      <g v-for="(it, i) in items" :key="it.t">
        <template v-if="inBox(it.need)">
          <rect class="box" :class="it.need ? 'good' : 'bad'" x="356" :y="60 + i * 35" width="296" height="29" rx="4" />
          <text :class="it.need ? 't-good' : 't-bad'" x="370" :y="75 + i * 35">{{ it.t }}</text>
          <text v-if="!it.need" class="t-end t-bad" style="font-size: 12px" x="640" :y="75 + i * 35">動かすのに要らない</text>
        </template>
      </g>
      <text v-if="n === 0" class="t-sub" x="12" y="134">フォルダの中身を全部入れ、</text>
      <text v-if="n === 0" class="t-sub" x="12" y="156">中でコンパイルして、そのまま渡す</text>
      <path v-if="n === 0" class="line" d="M252 145 H 334 m -8 -6 l 8 6 l -8 6" />
    </svg>
    <p class="fx-note">{{ n === 0 ? '動くので、気づかない。渡した相手は、ソースも、書いた人の PC のパスワードも読める。' : 'できたものだけを受け取る。前の段に置いてきたものは、渡す箱のどの層にも残らない。' }}</p>
  </div>
</template>
