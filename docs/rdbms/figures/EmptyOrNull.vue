<script setup lang="ts">
// rdbms/01 全体像:電話番号に入れたものと、検索の結果。
// PostgreSQL は samples/rdbms/01/empty.out。Oracle は公式の説明(空文字は NULL、NULL との連結は残りの文字)から
import { computed, ref } from 'vue'

const inputs = [
  { b: '03-0000-0001', o: '03-0000-0001', p: '03-0000-0001', oh: false, ph: false, ol: '佐藤 03-0000-0001', pl: '佐藤 03-0000-0001', n: '番号が入っていれば、どちらも同じ。試験のデータが、これだけだと、違いに気づかない。' },
  { b: '空のまま', o: 'NULL', p: "''(空の文字)", oh: true, ph: false, ol: '佐藤', pl: '佐藤', n: '同じ画面から、空のまま登録した。Oracle では「番号のない人」に出て、PostgreSQL では出ない。' },
  { b: 'NULL', o: 'NULL', p: 'NULL', oh: true, ph: true, ol: '佐藤', pl: 'NULL', n: '今度は、つないだときに違いが出る。PostgreSQL では、名前まで消えて、全部が NULL になる。' }
]
const n = ref(1)
const v = computed(() => inputs[n.value])
const rows = computed(() => [
  { t: '入っている値', o: v.value.o, p: v.value.p },
  { t: 'tel IS NULL で探す', o: v.value.oh ? '見つかる' : '見つからない', p: v.value.ph ? '見つかる' : '見つからない' },
  { t: "name || ' ' || tel", o: v.value.ol, p: v.value.pl }
])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>電話番号に入れたもの</span>
      <div class="fx-seg" role="radiogroup" aria-label="電話番号に入れたもの">
        <button v-for="(x, i) in inputs" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 172" role="img" aria-label="Oracle と PostgreSQL での、値と検索の結果">
      <text class="t-strong t-mid" x="325" y="14">Oracle</text>
      <text class="t-strong t-mid" x="555" y="14">PostgreSQL</text>
      <g v-for="(r, i) in rows" :key="r.t">
        <text :class="i === 2 ? 't-mono' : ''" style="font-size: 13px" x="20" :y="50 + i * 48">{{ r.t }}</text>
        <rect class="box" :class="r.o !== r.p ? 'accent' : ''" x="220" :y="32 + i * 48" width="210" height="36" rx="6" />
        <text class="t-mid" :class="r.o !== r.p ? 't-accent' : ''" x="325" :y="50 + i * 48">{{ r.o }}</text>
        <rect class="box" :class="r.o !== r.p ? 'accent' : ''" x="450" :y="32 + i * 48" width="210" height="36" rx="6" />
        <text class="t-mid" :class="r.o !== r.p ? 't-accent' : ''" x="555" :y="50 + i * 48">{{ r.p }}</text>
      </g>
    </svg>
    <p class="fx-note">{{ v.n }}</p>
  </div>
</template>
