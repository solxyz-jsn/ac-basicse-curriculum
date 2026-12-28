<script setup lang="ts">
// db-perf/01:結合の 2 つの方法。数値は samples/db-perf/01/join.out
import { ref } from 'vue'

const all = ref(false)
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>受注と明細の結合</span>
      <div class="fx-seg" role="radiogroup" aria-label="対象の件数">
        <button role="radio" :aria-checked="!all" @click="all = false">得意先 1 社(40 件)</button>
        <button role="radio" :aria-checked="all" @click="all = true">全件(199,000 件)</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 216" role="img" aria-label="結合の計画の木。下から上へ行が流れる">
      <rect class="box accent" x="220" y="10" width="240" height="50" rx="8" />
      <text class="t-strong t-mid" x="340" y="26">{{ all ? 'Hash Join' : 'Nested Loop' }}</text>
      <text class="t-sub t-mid" x="340" y="46">{{ all ? '398,000 行' : '80 行' }}</text>
      <path class="line" d="M180 128 L 268 66 m -9 1 l 9 -1 l -4 8" />
      <path class="line" d="M500 128 L 412 66 m 9 1 l -9 -1 l 4 8" />
      <rect class="box" x="30" y="132" width="290" height="72" rx="8" />
      <text class="t-strong t-mid" x="175" y="152">受注を読む(1 回)</text>
      <text class="t-sub t-mid" x="175" y="174">{{ all ? 'Seq Scan → 199,000 行' : 'Bitmap Heap Scan → 40 行' }}</text>
      <text class="t-sub t-mid" x="175" y="192">{{ all ? '1,870 ブロック。早見表(ハッシュ)を作る' : '42 ブロック' }}</text>
      <rect class="box" x="360" y="132" width="290" height="72" rx="8" />
      <text class="t-strong t-mid" x="505" y="152">明細を読む({{ all ? '1 回' : '40 回くり返す' }})</text>
      <text class="t-sub t-mid" x="505" y="174">{{ all ? 'Seq Scan → 400,000 行' : 'Index Scan → 2 行 × loops 40' }}</text>
      <text class="t-sub t-mid" x="505" y="192">{{ all ? '2,548 ブロック。1 行ずつ早見表と照らす' : '5 ブロック × 40 = 200 ブロック' }}</text>
    </svg>
    <p class="fx-note">{{ all ? '件数が多いときは、両方を 1 回ずつ通して読むほうが安い。もし Nested Loop で明細を引けば、5 ブロック × 199,000 回で約 100 万ブロックになる。' : '外側の 1 行ごとに、内側を索引で引く。外側が 40 行なら、40 回で済む。actual rows は 1 回あたりの行数なので、loops を掛けて読む。' }}</p>
  </div>
</template>
