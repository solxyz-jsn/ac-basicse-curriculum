<script setup lang="ts">
// nosql/02 全体像:samples/nosql/02/search.out(standard と cjk の分け方と、検索の結果)
import { computed, ref } from 'vue'

const cjk = ref(false)
const split = (s: string) => (cjk.value ? [...s].slice(0, -1).map((_, i) => s.slice(i, i + 2)) : [...s])
const docs = [
  { t: '京都', rest: 'の観光案内', want: true },
  { t: '東京都', rest: 'の地図', want: false },
  { t: '東京', rest: 'タワーの模型', want: false }
]
const query = computed(() => split('京都'))
const rows = computed(() => docs.map((d) => { const w = split(d.t); return { ...d, w, hit: w.some((x) => query.value.includes(x)) } }))
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>言葉の分け方</span>
      <div class="fx-seg" role="radiogroup" aria-label="言葉の分け方">
        <button role="radio" :aria-checked="!cjk" @click="cjk = false">1 文字ずつ(standard)</button>
        <button role="radio" :aria-checked="cjk" @click="cjk = true">2 文字ずつ(cjk)</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 190" role="img" aria-label="京都という検索語と、3 つの商品名の分け方と一致">
      <text class="t-strong" x="16" y="22">検索語「京都」</text>
      <g v-for="(w, i) in query" :key="w">
        <rect class="box accent" :x="230 + i * 62" y="8" width="54" height="28" rx="5" />
        <text class="t-mid" :x="257 + i * 62" y="22">{{ w }}</text>
      </g>
      <line class="line dash" x1="16" x2="664" y1="50" y2="50" />
      <g v-for="(r, j) in rows" :key="r.t">
        <text x="16" :y="80 + j * 42">{{ r.t }}{{ r.rest }}</text>
        <g v-for="(w, i) in r.w" :key="w">
          <rect class="box" :class="query.includes(w) ? 'accent' : ''" :x="230 + i * 62" :y="66 + j * 42" width="54" height="28" rx="5" />
          <text class="t-mid" :x="257 + i * 62" :y="80 + j * 42">{{ w }}</text>
        </g>
        <text class="t-strong" :class="r.hit === r.want ? 't-good' : 't-bad'" x="450" :y="80 + j * 42">{{ r.hit ? (r.want ? '見つかる' : '見つかる(ほしくない)') : '出ない' }}</text>
      </g>
    </svg>
    <p class="fx-note">{{ cjk ? '「東京タワー」は消えた。「東京都」には「京都」の 2 文字が含まれるので、まだ残る。取り除くには、「東京都」を 1 つの言葉だと知っている辞書が要る。' : '「京」か「都」の 1 文字があれば見つかる。初期の設定のまま日本語を入れると、関係のない商品がたくさん出る。' }}</p>
  </div>
</template>
