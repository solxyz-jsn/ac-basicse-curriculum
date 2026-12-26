<script setup lang="ts">
// detail-design/02 全体像:呼び出しの順。samples/detail-design/02/expected.txt の矢印と同じ
import { computed, ref } from 'vue'

const short = ref(false)
const who = ['画面', 'OrderService', 'StockService', 'OrderRepository']
const X = (i: number) => 80 + i * 172
const calls = computed(() => [
  { a: 0, b: 1, t: 'register(order)', r: false, bad: false },
  { a: 1, b: 2, t: 'reserve(P001, 3)', r: false, bad: false },
  { a: 2, b: 1, t: 'true', r: true, bad: false },
  { a: 1, b: 2, t: short.value ? 'reserve(P002, 50)' : 'reserve(P002, 5)', r: false, bad: false },
  { a: 2, b: 1, t: short.value ? 'false' : 'true', r: true, bad: short.value },
  ...(short.value
    ? [{ a: 1, b: 0, t: 'E004', r: true, bad: true }]
    : [{ a: 1, b: 3, t: 'save(order)', r: false, bad: false }, { a: 3, b: 1, t: 'A001', r: true, bad: false }, { a: 1, b: 0, t: 'A001', r: true, bad: false }])
])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>2 件目の在庫</span>
      <div class="fx-seg" role="radiogroup" aria-label="2 件目の在庫">
        <button role="radio" :aria-checked="!short" @click="short = false">足りる</button>
        <button role="radio" :aria-checked="short" @click="short = true">足りない</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 300" role="img" aria-label="画面、OrderService、StockService、OrderRepository の間の呼び出しを、上から順に並べた図">
      <g v-for="(w, i) in who" :key="w">
        <line class="line dash" :x1="X(i)" :x2="X(i)" y1="38" y2="292" />
        <rect class="box" :x="X(i) - 66" y="8" width="132" height="30" rx="4" />
        <text class="t-mid" :x="X(i)" y="23">{{ w }}</text>
      </g>
      <g v-for="(c, i) in calls" :key="i + c.t">
        <path class="line" :class="[c.bad ? 'bad' : c.r ? '' : 'accent', c.r ? 'dash' : '']" :d="`M${X(c.a)} ${66 + i * 26} H ${X(c.b)}`" />
        <path class="line" :class="c.bad ? 'bad' : c.r ? '' : 'accent'" :d="`M${X(c.b) + (c.b > c.a ? -7 : 7)} ${61 + i * 26} L ${X(c.b)} ${66 + i * 26} L ${X(c.b) + (c.b > c.a ? -7 : 7)} ${71 + i * 26}`" />
        <text class="t-mono t-mid halo" :class="c.bad ? 't-bad' : ''" :x="(X(c.a) + X(c.b)) / 2" :y="57 + i * 26">{{ c.t }}</text>
      </g>
    </svg>
    <p class="fx-note">{{ short ? 'save の矢印がない。在庫が足りなければ、保存は呼ばれない。では、1 件目の引き当てはどうなるのか。この図には書かれていない。' : '実線が呼び出し、破線が戻り。上から順に読む。保存は、すべての在庫を確かめた後に 1 回だけ呼ばれる。' }}</p>
  </div>
</template>
