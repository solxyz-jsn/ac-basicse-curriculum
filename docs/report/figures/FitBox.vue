<script setup lang="ts">
// report/02 全体像:80 mm の枠と、宛先の幅。値は samples/report/02/run.out(BIZ UDゴシック)。9 ポイントの幅は 103.7 × 9 ÷ 12
import { computed, ref } from 'vue'

const cases = [
  { b: '短い名前', s: '青葉商事株式会社 御中', mm: 44.4, pt: 12, cls: 'good', say: '枠に入る', n: '開発のときの見本は、たいていこの長さ。ここだけを見て「できた」と思ってしまう。' },
  { b: '長い名前、そのまま', s: '一般社団法人 全国業務改善推進協議会 関東支部 御中', mm: 103.7, pt: 12, cls: 'bad', say: '23.7 mm はみ出す', n: '封筒の窓から「御中」が消える。隣に日付があれば、重なって読めない。' },
  { b: '長い名前、小さくする', s: '一般社団法人 全国業務改善推進協議会 関東支部 御中', mm: 77.8, pt: 9, cls: 'good', say: '9 ポイントで入る', n: 'どこまで小さくしてよいかを、設計書で決める。それでも入らなければ、折り返すか、人が決める。' }
]
const K = 5.2
const n = ref(1)
const c = computed(() => cases[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>宛先</span>
      <div class="fx-seg" role="radiogroup" aria-label="宛先">
        <button v-for="(x, i) in cases" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 150" role="img" :aria-label="`幅 ${c.mm} ミリ。${c.say}`">
      <rect class="box" x="30" y="34" :width="80 * K" height="56" rx="4" />
      <text class="t-sub" style="font-size: 12px" x="30" y="20">封筒の窓 80 mm</text>
      <text :class="'t-' + c.cls" x="30" y="62" :style="{ fontSize: (c.pt * 25.4 / 72) * K + 'px' }" :textLength="c.mm * K" lengthAdjust="spacingAndGlyphs">{{ c.s }}</text>
      <path class="line" :class="c.cls" :d="`M30 104 H ${30 + c.mm * K} M30 98 v 12 M${30 + c.mm * K} 98 v 12`" />
      <text class="t-strong" :class="'t-' + c.cls" x="30" y="130">{{ c.mm }} mm({{ c.pt }} ポイント)</text>
      <text class="t-end t-strong" :class="'t-' + c.cls" x="650" y="130">{{ c.say }}</text>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
