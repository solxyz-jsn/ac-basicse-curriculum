<script setup lang="ts">
// auth/05 全体像:偽のサイトが中継したとき。番号とパスキーの結果は samples/auth/05/expected.txt
import { computed, ref } from 'vue'

const ways = [
  { b: 'パスワードだけ', a: 'sato-pass', z: 'sato-pass', ok: true, r: '本人として、ログインできてしまう', n: '偽のサイトは、受け取ったものを、そのまま本物に入れるだけ。' },
  { b: '+ 6 桁の番号', a: 'sato-pass / 番号', z: 'sato-pass / 番号', ok: true, r: '30 秒のうちなら、ログインできてしまう', n: '番号には、どのサイトのためのものかが入っていない。漏れたパスワードの悪用は止まるが、その場の中継は止まらない。' },
  { b: 'パスキー', a: '偽サイトの名前で署名', z: '偽サイトの名前で署名', ok: false, r: '名前が合わないので、断る', n: 'ブラウザーが、今開いているサイトの名前を混ぜて署名する。人が偽物だと気づかなくても、止まる。' }
]
const n = ref(1)
const w = computed(() => ways[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>方式</span>
      <div class="fx-seg" role="radiogroup" aria-label="ログインの方式">
        <button v-for="(x, i) in ways" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 166" role="img" aria-label="佐藤さんの入力が、偽のサイトを通って本物のサイトに届く様子">
      <rect class="box" x="10" y="30" width="96" height="56" rx="6" />
      <text class="t-strong t-mid" x="58" y="58">佐藤さん</text>
      <path class="line" d="M112 58 H 256 m -8 -6 l 8 6 l -8 6" />
      <text class="t-mid" x="184" y="40" style="font-size: 12px">{{ w.a }}</text>
      <rect class="box bad" x="262" y="30" width="136" height="56" rx="6" />
      <text class="t-strong t-mid t-bad" x="330" y="48">偽のサイト</text>
      <text class="t-mid t-sub" x="330" y="70" style="font-size: 12px">bank-example.net</text>
      <path class="line bad" d="M404 58 H 548 m -8 -6 l 8 6 l -8 6" />
      <text class="t-mid t-bad" x="476" y="40" style="font-size: 12px">{{ w.z }}</text>
      <rect class="box accent" x="554" y="30" width="120" height="56" rx="6" />
      <text class="t-strong t-mid" x="614" y="48">本物</text>
      <text class="t-mid t-sub" x="614" y="70" style="font-size: 12px">bank.example.com</text>
      <rect class="box" :class="w.ok ? 'bad' : 'good'" x="10" y="112" width="664" height="42" rx="6" />
      <text class="t-strong" :class="w.ok ? 't-bad' : 't-good'" x="26" y="133">{{ w.r }}</text>
    </svg>
    <p class="fx-note">{{ w.n }}</p>
  </div>
</template>
