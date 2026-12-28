<script setup lang="ts">
// concurrency/01:鍵の取り方と、待ち続けるかどうか。samples/concurrency/01/TryLock.java
import { computed, ref } from 'vue'

const cases = [
  { b: 'lock()', c: 'bad', a: '大阪の鍵を待つ', z: '東京の鍵を待つ', r: '2 本とも、永久に待つ', n: '例外は出ず、CPU も使わない。画面が返ってこないという問い合わせで気づく。' },
  { b: 'tryLock(1 秒)', c: 'accent', a: '1 秒であきらめる', z: '1 秒であきらめる', r: '処理は戻るが、どちらの移動もできていない', n: '止まり続けることはなくなる。失敗として記録し、やり直すかどうかを決める必要がある。' },
  { b: '取る順をそろえる', c: 'good', a: '大阪 → 東京 の順で取る', z: '大阪 → 東京 の順で取る', r: '後から来たほうが待ち、2 つとも終わる', n: '倉庫コードの小さい順など、向きに関係ない決まりで取る。根本の直し方はこれ。' }
]
const n = ref(0)
const c = computed(() => cases[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>鍵の取り方</span>
      <div class="fx-seg" role="radiogroup" aria-label="鍵の取り方">
        <button v-for="(x, i) in cases" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 168" role="img" aria-label="東京から大阪、大阪から東京への移動が同時に来たときの、2 本のスレッドの様子">
      <template v-for="(row, i) in [{ t: 'A: 東京 → 大阪', own: n === 2 ? '' : '東京の鍵を持つ', w: c.a }, { t: 'B: 大阪 → 東京', own: n === 2 ? '' : '大阪の鍵を持つ', w: c.z }]" :key="i">
        <text class="t-strong" x="16" :y="34 + i * 52">{{ row.t }}</text>
        <template v-if="row.own">
          <rect class="box" x="170" :y="14 + i * 52" width="160" height="40" rx="6" />
          <text class="t-mid" x="250" :y="34 + i * 52">{{ row.own }}</text>
          <path class="line" :d="`M334 ${34 + i * 52} h 34 m -7 -5 l 7 5 l -7 5`" />
        </template>
        <rect class="box" :class="c.c" :x="row.own ? 376 : 170" :y="14 + i * 52" :width="row.own ? 288 : 494" height="40" rx="6" />
        <text class="t-mid" :class="'t-' + c.c" :x="row.own ? 520 : 417" :y="34 + i * 52">{{ row.w }}</text>
      </template>
      <text class="t-strong" :class="'t-' + c.c" x="16" y="144">{{ c.r }}</text>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
