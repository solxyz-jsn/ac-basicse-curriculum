<script setup lang="ts">
// cs/03 全体像:文字によって、入る文字コードと入らない文字コードがある
// 可否は Java 21 の CharsetEncoder.canEncode で調べた値
import { computed, ref } from 'vue'

const chars = [
  { c: 'あ', sjis: true, ms: true, note: 'ひらがな、カタカナ、よく使う漢字は、どれにも入る。' },
  { c: '①', sjis: false, ms: true, note: 'Windows のために足された文字。機種依存文字と呼ばれてきた。㈱ や ㌔ も同じ。' },
  { c: '髙', sjis: false, ms: true, note: '「はしごだか」。人の名前によく出る。「高」とは別の文字として扱われる。' },
  { c: '〜', sjis: true, ms: false, note: '見た目が同じ「～」(U+FF5E)は、逆に MS932 にだけ入る。Mac で作った文章を取り込むと、ここで ? になる。' },
  { c: '𠮷', sjis: false, ms: false, note: '「つちよし」。UTF-8 でしか書けない。しかも 4 バイトになる。' }
]
const n = ref(2)
const c = computed(() => chars[n.value])
const rows = computed(() => [
  { t: 'Shift_JIS', s: '規格どおり', ok: c.value.sjis },
  { t: 'MS932', s: 'Windows で広がったもの', ok: c.value.ms },
  { t: 'UTF-8', s: 'Unicode の文字すべて', ok: true }
])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>書きたい文字</span>
      <div class="fx-seg" role="radiogroup" aria-label="書きたい文字">
        <button v-for="(x, i) in chars" :key="x.c" role="radio" :aria-checked="n === i" @click="n = i">{{ x.c }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 168" role="img" aria-label="選んだ文字を、3 つの文字コードで書けるか">
      <rect class="box accent" x="20" y="34" width="100" height="100" rx="8" />
      <text class="t-mid" x="70" y="84" style="font-size: 44px">{{ c.c }}</text>
      <g v-for="(r, i) in rows" :key="r.t">
        <path class="line" :class="r.ok ? 'good' : 'bad'" :d="`M126 84 L 204 ${32 + i * 52}`" />
        <rect class="box" :class="r.ok ? 'good' : 'bad'" x="210" :y="10 + i * 52" width="450" height="44" rx="6" />
        <text class="t-strong" x="226" :y="32 + i * 52">{{ r.t }}</text>
        <text class="t-sub" x="310" :y="32 + i * 52">{{ r.s }}</text>
        <text class="t-strong t-end" :class="r.ok ? 't-good' : 't-bad'" x="644" :y="32 + i * 52">{{ r.ok ? '書ける' : '? になる' }}</text>
      </g>
    </svg>
    <p class="fx-note">{{ c.note }}</p>
  </div>
</template>
