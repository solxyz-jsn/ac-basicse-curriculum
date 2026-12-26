<script setup lang="ts">
// batch/02 全体像:2 回目の動かし方と結果。samples/batch/02 を、実際に 3 通りで動かした
import { computed, ref } from 'vue'

const all = ['A001', 'A002', 'A003', 'A004', 'A005', 'A006', 'A007', 'A008']
const modes = [
  { b: '同じ引数', file: all, skip: 3, db: all, ok: true, r: '8 件。終了コード 0', n: '「3 件読んだ」の記録があるので、4 件目の A004 から読む。' },
  { b: '引数を変える', file: all, skip: 0, db: all.slice(0, 3), ok: false, r: 'A001 が重複して、止まる。終了コード 8', n: '別の仕事だと見なされ、はじめから読む。主キーがなければ、二重に入っていた。' },
  { b: '同じ引数、A001 の行を消した', file: all.slice(1), skip: 3, db: all.filter(x => x !== 'A004'), ok: false, r: '7 件。A004 がない。終了コード 0', n: '覚えているのは、件数だけ。1 行減ったファイルでは、4 件目は A005 になる。正常に終わるので、だれも気づかない。' }
]
const n = ref(0)
const m = computed(() => modes[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>2 回目</span>
      <div class="fx-seg" role="radiogroup" aria-label="2 回目の動かし方">
        <button v-for="(x, i) in modes" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 190" role="img" aria-label="2 回目のファイルで読み飛ばす行と、終わった後の DB">
      <text class="t-sub" x="20" y="34">ファイル</text>
      <g v-for="(r, i) in m.file" :key="r">
        <rect class="box" :class="i < m.skip ? 'dash' : 'accent'" :x="100 + i * 70" y="18" width="64" height="32" rx="4" :opacity="i < m.skip ? 0.5 : 1" />
        <text class="t-mono t-mid" style="font-size: 13px" :class="i < m.skip ? 't-sub' : 't-accent'" :x="132 + i * 70" y="34">{{ r }}</text>
      </g>
      <path class="line accent" :d="`M${97 + m.skip * 70} 10 V 72`" />
      <text class="t-accent" :x="104 + m.skip * 70" y="68">{{ m.skip ? 'ここから読む(3 件は読み飛ばす)' : 'はじめから読む' }}</text>
      <text class="t-sub" x="20" y="110">DB</text>
      <g v-for="(r, i) in all" :key="'d' + r">
        <rect class="box" :class="m.db.includes(r) ? 'good' : 'bad dash'" :x="100 + i * 70" y="94" width="64" height="32" rx="4" />
        <text class="t-mono t-mid" style="font-size: 13px" :class="m.db.includes(r) ? 't-good' : 't-bad'" :x="132 + i * 70" y="110">{{ m.db.includes(r) ? r : 'なし' }}</text>
      </g>
      <rect class="box" :class="m.ok ? 'good' : 'bad'" x="20" y="144" width="640" height="38" rx="6" />
      <text class="t-strong" :class="m.ok ? 't-good' : 't-bad'" x="36" y="163">{{ m.r }}</text>
    </svg>
    <p class="fx-note">{{ m.n }}</p>
  </div>
</template>
