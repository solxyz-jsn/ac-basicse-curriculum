<script setup lang="ts">
// spring-data/03 全体像:間違いに気づく時期。各レッスンの「手を動かす」で、実際に間違えて確かめた
import { computed, ref } from 'vue'

const stages = ['コンパイル', '起動', '呼んだとき', '気づかない']
const kinds = [
  { b: 'メソッドや引数の名前', a: [2, 1, 0, 2], n: 'MyBatis は XML の id、JPA は findBy… の名前、Doma は SQL ファイルの引数、JdbcClient は :from の名前を間違えた場合。' },
  { b: '列の名前', a: [2, 1, 2, 2], n: 'JPA は、ddl-auto: validate にしておくと、起動のときに表と比べる。ほかは、DB に SQL が届いて初めて分かる。' },
  { b: '列と項目の対応', a: [3, 1, 2, 2], n: 'MyBatis は、対応する項目のない列を黙って読み飛ばし、項目は null のままになる。画面を見るか、テストで確かめる。' }
]
const ways = ['MyBatis', 'JPA', 'Doma', 'JdbcClient']
const n = ref(0)
const k = computed(() => kinds[n.value])
const cls = (s: number) => ['good', 'good', 'accent', 'bad'][s]
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>間違えたところ</span>
      <div class="fx-seg" role="radiogroup" aria-label="間違いの種類">
        <button v-for="(x, i) in kinds" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 186" role="img" aria-label="方式ごとに、間違いに気づく時期">
      <text v-for="(s, i) in stages" :key="s" class="t-sub t-mid" :x="190 + i * 138" y="12">{{ s }}</text>
      <path v-for="i in 4" :key="i" class="line dash" :d="k.a.map((c, r) => (c === i - 1 ? '' : `M${52 + i * 138} ${26 + r * 40} V ${66 + r * 40}`)).join(' ')" />
      <g v-for="(w, i) in ways" :key="w">
        <text class="t-strong" x="20" :y="46 + i * 40">{{ w }}</text>
        <rect class="box" :class="cls(k.a[i])" :x="134 + k.a[i] * 138" :y="30 + i * 40" width="112" height="32" rx="6" />
        <text class="t-mid" :class="'t-' + cls(k.a[i])" :x="190 + k.a[i] * 138" :y="46 + i * 40">{{ k.a[i] === 3 ? 'null になる' : 'エラー' }}</text>
      </g>
    </svg>
    <p class="fx-note">左にあるほど、早く気づける。{{ k.n }}</p>
  </div>
</template>
