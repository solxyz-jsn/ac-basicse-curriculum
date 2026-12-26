<script setup lang="ts">
// migration/03 全体像:samples/migration/03 の old.csv、new.csv、expected.txt
import { ref } from 'vue'

const each = ref(true)
const rows = [
  { no: 'B001', o: '11,005', w: '11,005', k: '一致', c: '' },
  { no: 'B002', o: '3,666', w: '3,666', k: '一致', c: '' },
  { no: 'B003', o: '55,000', w: '52,800', k: '調べる(値引きが 2 回?)', c: 'bad' },
  { no: 'B004', o: '9,776', w: '9,777', k: '端数。合意済み', c: 'good' },
  { no: 'B005', o: '13,200', w: '-', k: '調べる(新にない)', c: 'bad' },
  { no: 'B006', o: '8,554', w: '8,555', k: '端数。合意済み', c: 'good' },
  { no: 'B007', o: '-', w: '2,200', k: '調べる(新にだけある)', c: 'bad' }
]
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>比べ方</span>
      <div class="fx-seg" role="radiogroup" aria-label="比べ方">
        <button role="radio" :aria-checked="!each" @click="each = false">件数と合計だけ</button>
        <button role="radio" :aria-checked="each" @click="each = true">1 件ずつ</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 236" role="img" aria-label="旧システムと新システムの請求額の比較">
      <text class="t-sub" x="16" y="12">請求番号</text>
      <text class="t-sub t-end" x="230" y="12">旧</text>
      <text class="t-sub t-end" x="350" y="12">新</text>
      <text class="t-sub" x="390" y="12">判断</text>
      <template v-if="each">
        <g v-for="(r, i) in rows" :key="r.no">
          <rect class="box" :class="r.c" x="10" :y="24 + i * 30" width="660" height="26" rx="5" />
          <text class="t-mono" x="22" :y="37 + i * 30">{{ r.no }}</text>
          <text class="t-end" x="230" :y="37 + i * 30">{{ r.o }}</text>
          <text class="t-end" x="350" :y="37 + i * 30">{{ r.w }}</text>
          <text :class="r.c === 'bad' ? 't-bad' : r.c === 'good' ? 't-good' : 't-sub'" x="390" :y="37 + i * 30">{{ r.k }}</text>
        </g>
      </template>
      <template v-else>
        <rect class="box good" x="10" y="24" width="660" height="40" rx="5" />
        <text x="22" y="44">件数</text>
        <text class="t-end" x="230" y="44">6</text>
        <text class="t-end" x="350" y="44">6</text>
        <text class="t-good" x="390" y="44">合っている</text>
        <rect class="box bad" x="10" y="74" width="660" height="40" rx="5" />
        <text x="22" y="94">合計</text>
        <text class="t-end" x="230" y="94">101,201</text>
        <text class="t-end" x="350" y="94">88,003</text>
        <text class="t-bad" x="390" y="94">13,198 円の差。どこから調べる?</text>
      </template>
    </svg>
    <p class="fx-note">{{ each ? '端数の 2 件は、決めてあった差。残りの 3 件だけを調べればよい。' : '件数は、偶然合っている。1 件足りず、別の 1 件が余っていた。合計の差からは、原因が 3 つあることも分からない。' }}</p>
  </div>
</template>
