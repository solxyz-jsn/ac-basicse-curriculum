<script setup lang="ts">
// rdbms/02 全体像:途中の失敗。PostgreSQL は samples/rdbms/02/error.out。Oracle は「失敗した 1 文だけを取り消す」動きから
import { computed, ref } from 'vue'

const opts = ['PostgreSQL', 'PostgreSQL + SAVEPOINT', 'Oracle']
const n = ref(0)
const all = computed(() => n.value === 0)
const notes = [
  '1 つの失敗で、全部が取り消された。COMMIT はエラーを出さないので、Java の側は、登録できたと思い込む。',
  '失敗してもよい INSERT の前に、戻る場所を作っておく。そこまで戻れば、続けられる。',
  '失敗した 1 文だけが取り消される。この動きを当てにした Java のコードが、移した後に落ちる。'
]
const rows = computed(() => [
  { s: 'INSERT A002', r: all.value ? '登録(後で取り消される)' : '登録', c: all.value ? 'bad' : 'good' },
  { s: 'INSERT A001(前からある)', r: n.value === 1 ? '失敗 → 戻る場所まで戻る' : '失敗', c: 'bad' },
  { s: 'INSERT A003', r: all.value ? '断られる(aborted)' : '登録', c: all.value ? 'bad' : 'good' },
  { s: 'COMMIT', r: all.value ? '中身は ROLLBACK' : '確定', c: all.value ? 'bad' : 'good' }
])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>動かす DB</span>
      <div class="fx-seg" role="radiogroup" aria-label="動かす DB">
        <button v-for="(x, i) in opts" :key="x" role="radio" :aria-checked="n === i" @click="n = i">{{ x }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 204" role="img" aria-label="4 つの SQL の結果と、残った件数">
      <g v-for="(r, i) in rows" :key="r.s">
        <rect class="box" x="20" :y="8 + i * 38" width="280" height="30" rx="4" />
        <text class="t-mono" style="font-size: 13px" x="34" :y="23 + i * 38">{{ r.s }}</text>
        <path class="line" :class="r.c" :d="`M306 ${23 + i * 38} H 336 m -8 -6 l 8 6 l -8 6`" />
        <rect class="box" :class="r.c" x="342" :y="8 + i * 38" width="318" height="30" rx="4" />
        <text :class="'t-' + r.c" x="356" :y="23 + i * 38">{{ r.r }}</text>
      </g>
      <rect class="box" :class="all ? 'bad' : 'good'" x="20" y="164" width="640" height="34" rx="6" />
      <text class="t-strong" :class="all ? 't-bad' : 't-good'" x="34" y="181">{{ all ? '残ったのは、前からある A001 の 1 件だけ' : '残ったのは、A001、A002、A003 の 3 件' }}</text>
    </svg>
    <p class="fx-note">{{ notes[n] }}</p>
  </div>
</template>
