<script setup lang="ts">
// report/01 全体像:件数とページ。計算は samples/report/01/Main.java の pages と同じ(1 ページ 5 件)
import { computed, ref } from 'vue'

const opts = [0, 3, 5, 6, 11]
const n = ref(3)
const count = computed(() => opts[n.value])
const pages = computed(() => Math.max(1, Math.ceil(count.value / 5)))
const rows = (p: number) => Math.max(0, Math.min(5, count.value - (p - 1) * 5))
const notes = [
  '見出しだけの紙を出すのか、出さないのか。見本には描かれていない。',
  'お客さんの見本は、たいていこれ。何も決めなくても、きれいに収まる。',
  'ちょうど 1 ページ。計算を間違えると、何も書いていない 2 枚目が出る。',
  '合計のために、もう 1 枚。1 枚目の下に「次のページへ」と途中の合計を出すか。見出しは 2 枚目にも要るか。',
  '3 枚目は、明細 1 件と合計だけ。ページ番号がないと、紙がばらばらになったとき、順番が分からない。'
]
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>明細の件数</span>
      <div class="fx-seg" role="radiogroup" aria-label="明細の件数">
        <button v-for="(x, i) in opts" :key="x" role="radio" :aria-checked="n === i" @click="n = i">{{ x }} 件</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 236" role="img" :aria-label="`${count} 件で ${pages} ページ`">
      <g v-for="p in pages" :key="p">
        <rect class="box" :x="12 + (p - 1) * 222" y="8" width="210" height="220" rx="4" />
        <text class="t-strong" :x="26 + (p - 1) * 222" y="26">青葉商事 御中</text>
        <text class="t-end t-sub" style="font-size: 12px" :x="208 + (p - 1) * 222" y="26">{{ p }}/{{ pages }}</text>
        <path class="line" :d="`M${26 + (p - 1) * 222} 40 h 182`" />
        <g v-for="r in rows(p)" :key="r">
          <text class="t-sub" style="font-size: 12px" :x="26 + (p - 1) * 222" :y="56 + (r - 1) * 24">明細 {{ (p - 1) * 5 + r }}</text>
          <rect class="box" :x="150 + (p - 1) * 222" :y="49 + (r - 1) * 24" width="58" height="14" rx="2" />
        </g>
        <text v-if="count === 0" class="t-mid t-bad" x="117" y="110">紙を出す?</text>
        <rect class="box" :class="p === pages ? 'good' : 'accent'" :x="26 + (p - 1) * 222" :y="p === pages ? 48 + rows(p) * 24 : 172" width="182" height="26" rx="3" />
        <text class="t-mid" :class="p === pages ? 't-good' : 't-accent'" style="font-size: 12px" :x="117 + (p - 1) * 222" :y="p === pages ? 61 + rows(p) * 24 : 185">{{ p === pages ? '合計' : '次のページへ' }}</text>
      </g>
    </svg>
    <p class="fx-note">{{ notes[n] }}</p>
  </div>
</template>
