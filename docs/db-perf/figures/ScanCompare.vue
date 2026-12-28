<script setup lang="ts">
// db-perf/01 全体像:得意先 1 社の受注 40 件を探すのに読むブロック。samples/db-perf/01/scan.out(1870 と 42)
// 1 マスは約 9 ブロック。索引ありの色の付いたマスは、散らばっていることを示すための例
import { ref } from 'vue'

const index = ref(false)
const cells = 208
const hit = (i: number) => (i * i * 7 + i * 13) % 53 < 8
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>customer_id の索引</span>
      <div class="fx-seg" role="radiogroup" aria-label="索引の有無">
        <button role="radio" :aria-checked="!index" @click="index = false">なし</button>
        <button role="radio" :aria-checked="index" @click="index = true">あり</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 200" role="img" aria-label="受注の表のブロックのうち、読んだ部分">
      <text class="t-strong" x="16" y="16">受注の表(200,000 件、1,870 ブロック)</text>
      <rect v-for="i in cells" :key="i" class="box" :class="index ? (hit(i) ? 'good' : '') : 'bad'" :x="16 + ((i - 1) % 26) * 18" :y="34 + Math.floor((i - 1) / 26) * 16" width="15" height="13" rx="2" />
      <template v-if="index">
        <rect class="box good" x="520" y="34" width="144" height="58" rx="8" />
        <text class="t-strong t-mid" x="592" y="54">索引</text>
        <text class="t-sub t-mid" x="592" y="76">2 ブロックだけ読む</text>
        <text class="t-sub" x="500" y="116">場所が分かるので、</text>
        <text class="t-sub" x="500" y="136">その 40 か所だけを読む</text>
      </template>
      <template v-else>
        <text class="t-sub" x="500" y="54">どこにあるか分からない</text>
        <text class="t-sub" x="500" y="74">ので、全部を読む</text>
      </template>
      <text class="t-strong" :class="index ? 't-good' : 't-bad'" x="16" y="184">読んだ量 {{ index ? '42' : '1,870' }} ブロック → 見つかった行 40 件{{ index ? '' : '(捨てた行 199,960 件)' }}</text>
    </svg>
    <p class="fx-note">{{ index ? '結果は同じ 40 件。読む量は 45 分の 1 になった。表が 10 倍に育っても、読む量はほとんど変わらない。' : '40 件のために 200,000 件を読み、199,960 件を捨てている。今は速くても、件数に比例して遅くなっていく。' }}</p>
  </div>
</template>
