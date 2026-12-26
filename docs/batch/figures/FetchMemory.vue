<script setup lang="ts">
// batch/04 全体像:読み方とメモリ。結果は samples/batch/04/read.out(60 万件、-Xmx64m)
import { computed, ref } from 'vue'

const modes = [
  { b: '指定なし', once: '60 万件を、1 回で', ok: false, r: 'メモリが足りない: Java heap space', n: 'PostgreSQL のドライバーは、何も言わなければ、結果を全部受け取ってから返す。最初の rs.next() の前に落ちる。' },
  { b: '1,000 件ずつ', once: '1,000 件を、600 回', ok: true, r: '600000 件を読んだ', n: '読み終わった分は捨て、次の 1,000 件を受け取る。件数が増えても、使うメモリは変わらない。' },
  { b: '1,000 件ずつ + 自動コミット', once: '60 万件を、1 回で', ok: false, r: 'メモリが足りない: Java heap space', n: 'トランザクションの中でないと、1,000 の指定は無視される。エラーも警告も出ない。' }
]
const n = ref(0)
const m = computed(() => modes[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>読み方</span>
      <div class="fx-seg" role="radiogroup" aria-label="読み方">
        <button v-for="(x, i) in modes" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 196" role="img" aria-label="DB から届く件数と、アプリのメモリの使い方">
      <rect class="box" x="20" y="10" width="150" height="120" rx="8" />
      <text class="t-strong t-mid" x="95" y="30">DB</text>
      <rect v-for="i in 8" :key="i" class="box accent" x="40" :y="42 + (i - 1) * 10" width="110" height="8" rx="1" />
      <path class="line" :class="m.ok ? 'good' : 'bad'" d="M178 78 H 372 m -8 -6 l 8 6 l -8 6" />
      <text class="t-mid" :class="m.ok ? 't-good' : 't-bad'" x="275" y="60">{{ m.once }}</text>
      <text class="t-strong" x="384" y="14">アプリのメモリ(64 MB)</text>
      <rect class="box" x="384" y="28" width="276" height="102" rx="8" />
      <template v-if="m.ok">
        <rect class="box good" x="396" y="108" width="252" height="10" rx="1" />
        <text class="t-good" x="396" y="92">いつも 1,000 件だけ</text>
      </template>
      <template v-else>
        <rect v-for="i in 8" :key="'m' + i" class="box bad" x="396" :y="108 - (i - 1) * 10" width="252" height="8" rx="1" />
        <text class="t-strong t-bad t-mid halo" x="522" y="78">入りきらない</text>
      </template>
      <rect class="box" :class="m.ok ? 'good' : 'bad'" x="20" y="148" width="640" height="40" rx="6" />
      <text class="t-strong" :class="m.ok ? 't-good' : 't-bad'" x="36" y="168">{{ m.r }}</text>
    </svg>
    <p class="fx-note">{{ m.n }}</p>
  </div>
</template>
